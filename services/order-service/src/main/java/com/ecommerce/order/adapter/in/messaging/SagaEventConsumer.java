package com.ecommerce.order.adapter.in.messaging;

import com.ecommerce.events.inventory.StockReservationFailedEvent;
import com.ecommerce.events.payment.PaymentFailedEvent;
import com.ecommerce.events.payment.PaymentProcessedEvent;
import com.ecommerce.order.application.port.out.NotificationPort;
import com.ecommerce.order.application.port.out.OrderRepository;
import com.ecommerce.order.domain.model.Order;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Slf4j
public class SagaEventConsumer {

    private final OrderRepository orderRepository;
    private final NotificationPort notificationPort;

    /**
     * Saga step: payment succeeded → confirm order.
     */
    @KafkaListener(topics = "payment.processed", groupId = "order-service",
            properties = {"spring.json.value.default.type=com.ecommerce.events.payment.PaymentProcessedEvent"})
    @Transactional
    public void onPaymentProcessed(PaymentProcessedEvent event) {
        log.info("Saga: PaymentProcessed orderId={}", event.orderId());
        orderRepository.findById(event.orderId()).ifPresent(order -> {
            order.confirm();
            orderRepository.save(order);
            log.info("Order confirmed orderId={}", order.getId());
            notificationPort.sendOrderConfirmed(order.getUserEmail(), order.getId(), order.getTotalAmount().toPlainString());
        });
    }

    /**
     * Saga compensating: payment failed → mark order failed.
     */
    @KafkaListener(topics = "payment.failed", groupId = "order-service",
            properties = {"spring.json.value.default.type=com.ecommerce.events.payment.PaymentFailedEvent"})
    @Transactional
    public void onPaymentFailed(PaymentFailedEvent event) {
        log.warn("Saga: PaymentFailed orderId={} reason={}", event.orderId(), event.reason());
        orderRepository.findById(event.orderId()).ifPresent(order -> {
            order.markPaymentFailed();
            orderRepository.save(order);
            notificationPort.sendPaymentFailed(order.getUserEmail(), order.getId(), event.reason());
        });
    }

    /**
     * Saga compensating: stock reservation failed → cancel order.
     */
    @KafkaListener(topics = "stock.reservation.failed", groupId = "order-service",
            properties = {"spring.json.value.default.type=com.ecommerce.events.inventory.StockReservationFailedEvent"})
    @Transactional
    public void onStockReservationFailed(StockReservationFailedEvent event) {
        log.warn("Saga: StockReservationFailed orderId={} reason={}", event.orderId(), event.reason());
        orderRepository.findById(event.orderId()).ifPresent(order -> {
            order.cancel("Stock unavailable: " + event.reason());
            orderRepository.save(order);
            notificationPort.sendOrderCancelled(order.getUserEmail(), order.getId(), "Stock unavailable: " + event.reason());
        });
    }
}
