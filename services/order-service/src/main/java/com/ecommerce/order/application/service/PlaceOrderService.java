package com.ecommerce.order.application.service;

import com.ecommerce.events.order.OrderCreatedEvent;
import com.ecommerce.order.application.port.in.PlaceOrderUseCase;
import com.ecommerce.order.application.port.out.*;
import com.ecommerce.order.domain.exception.EmptyCartException;
import com.ecommerce.order.domain.exception.OutOfStockException;
import com.ecommerce.order.domain.exception.ProductUnavailableException;
import com.ecommerce.order.domain.model.*;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Core Saga choreography entry point.
 *
 * Flow:
 * 1. Sync: gRPC stock check (fast-fail before saga)
 * 2. Sync: gRPC product price fetch
 * 3. DB transaction: save Order (PENDING) + OutboxMessage atomically
 * 4. Outbox poller publishes OrderCreatedEvent → Kafka → inventory-service (saga step 1)
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PlaceOrderService implements PlaceOrderUseCase {

    private final OrderRepository orderRepository;
    private final OutboxRepository outboxRepository;
    private final ProductPriceGateway productPriceGateway;
    private final StockCheckGateway stockCheckGateway;
    private final CartGateway cartGateway;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public Order placeOrder(Command command) {
        // Step 0 — fetch cart items for this user
        List<CartGateway.CartItem> cartItems = cartGateway.getCartItems(command.userId());
        if (cartItems.isEmpty()) {
            throw new EmptyCartException("Cart is empty");
        }

        List<String> productIds = cartItems.stream()
                .map(CartGateway.CartItem::productId).toList();

        // Step 1 — sync gRPC: check stock availability (fast-fail)
        List<StockCheckGateway.StockItem> stockItems = cartItems.stream()
                .map(i -> new StockCheckGateway.StockItem(i.productId(), i.quantity()))
                .toList();
        StockCheckGateway.StockCheckResult stockCheck = stockCheckGateway.checkStock(stockItems);
        if (!stockCheck.allAvailable()) {
            throw new OutOfStockException("One or more items out of stock");
        }

        // Step 2 — sync gRPC: fetch current prices for order snapshot
        Map<String, ProductPriceGateway.ProductPrice> prices = productPriceGateway.getPrices(productIds);

        List<OrderItem> orderItems = cartItems.stream()
                .map(i -> {
                    ProductPriceGateway.ProductPrice price = prices.get(i.productId());
                    if (price == null || !price.active()) {
                        throw new ProductUnavailableException("Product unavailable: " + i.productId());
                    }
                    return new OrderItem(i.productId(), price.name(), i.quantity(), price.price());
                })
                .toList();

        BigDecimal total = orderItems.stream()
                .map(OrderItem::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Step 3 — save Order (PENDING)
        Order order = new Order(
                UUID.randomUUID().toString(), command.userId(), command.userEmail(), orderItems,
                OrderStatus.PENDING, command.shippingAddress(), total,
                Instant.now(), Instant.now()
        );
        Order saved = orderRepository.save(order);

        // Step 4 — save OutboxMessage in same transaction (Outbox pattern)
        saveOutboxMessage(saved);

        log.info("Order placed orderId={} userId={} total={}", saved.getId(), saved.getUserId(), total);
        return saved;
    }

    private void saveOutboxMessage(Order order) {
        OrderCreatedEvent event = new OrderCreatedEvent(
                UUID.randomUUID().toString(),
                order.getId(), order.getUserId(),
                order.getItems().stream()
                        .map(i -> new OrderCreatedEvent.OrderItem(
                                i.productId(), i.productName(), i.quantity(), i.unitPrice()))
                        .toList(),
                order.getTotalAmount(), order.getShippingAddress(), Instant.now()
        );

        try {
            String payload = objectMapper.writeValueAsString(event);
            OutboxMessage outbox = new OutboxMessage(
                    UUID.randomUUID().toString(), order.getId(), "Order",
                    "OrderCreatedEvent", payload, "order.created",
                    false, 0, Instant.now(), null
            );
            outboxRepository.save(outbox);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize outbox message", e);
        }
    }
}
