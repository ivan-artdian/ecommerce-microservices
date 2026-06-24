package com.ecommerce.inventory.adapter.in.messaging;

import com.ecommerce.events.order.OrderCancelledEvent;
import com.ecommerce.events.order.OrderCreatedEvent;
import com.ecommerce.inventory.application.port.in.ReleaseStockUseCase;
import com.ecommerce.inventory.application.port.in.ReserveStockUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderEventConsumer {

    private final ReserveStockUseCase reserveStockUseCase;
    private final ReleaseStockUseCase releaseStockUseCase;

    @KafkaListener(topics = "order.created", groupId = "inventory-service",
            properties = {"spring.json.value.default.type=com.ecommerce.events.order.OrderCreatedEvent"})
    public void onOrderCreated(OrderCreatedEvent event) {
        log.info("Processing OrderCreatedEvent orderId={}", event.orderId());

        List<ReserveStockUseCase.ReservationItem> items = event.items().stream()
                .map(i -> new ReserveStockUseCase.ReservationItem(i.productId(), i.quantity()))
                .toList();

        reserveStockUseCase.reserve(event.orderId(), event.userId(), event.totalAmount(), items);
    }

    @KafkaListener(topics = "order.cancelled", groupId = "inventory-service",
            properties = {"spring.json.value.default.type=com.ecommerce.events.order.OrderCancelledEvent"})
    public void onOrderCancelled(OrderCancelledEvent event) {
        log.info("Processing OrderCancelledEvent orderId={}", event.orderId());
        // Compensating transaction: release reserved stock
        // Items come from a separate query in real impl; simplified here
        log.warn("Stock release for orderId={} requires order items — lookup needed in production", event.orderId());
    }
}
