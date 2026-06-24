package com.ecommerce.order.adapter.out.messaging;

import com.ecommerce.order.application.port.out.NotificationPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class RabbitMQNotificationAdapter implements NotificationPort {

    private final RabbitTemplate rabbitTemplate;

    @Value("${notification.exchange}")
    private String exchange;

    @Value("${notification.routing-key}")
    private String routingKey;

    private record NotificationMessage(String recipientEmail, String subject, String body, String type) {}

    @Override
    public void sendOrderConfirmed(String email, String orderId, String total) {
        send(new NotificationMessage(
                email,
                "Order Confirmed — #" + orderId.substring(0, 8),
                "Your order #" + orderId + " has been confirmed. Total: $" + total + ". We will notify you when it ships.",
                "ORDER_CONFIRMED"
        ));
    }

    @Override
    public void sendPaymentFailed(String email, String orderId, String reason) {
        send(new NotificationMessage(
                email,
                "Payment Failed — Order #" + orderId.substring(0, 8),
                "Payment for order #" + orderId + " could not be processed. Reason: " + reason + ". Please try again.",
                "PAYMENT_FAILED"
        ));
    }

    @Override
    public void sendOrderCancelled(String email, String orderId, String reason) {
        send(new NotificationMessage(
                email,
                "Order Cancelled — #" + orderId.substring(0, 8),
                "Your order #" + orderId + " has been cancelled. Reason: " + reason,
                "ORDER_CANCELLED"
        ));
    }

    @Override
    public void sendShipmentDispatched(String email, String orderId) {
        send(new NotificationMessage(
                email,
                "Your Order Has Shipped — #" + orderId.substring(0, 8),
                "Great news! Your order #" + orderId + " has been dispatched and is on its way.",
                "SHIPMENT_DISPATCHED"
        ));
    }

    @Override
    public void sendOrderDelivered(String email, String orderId) {
        send(new NotificationMessage(
                email,
                "Order Delivered — #" + orderId.substring(0, 8),
                "Your order #" + orderId + " has been delivered. Thank you for shopping with us!",
                "ORDER_DELIVERED"
        ));
    }

    private void send(NotificationMessage message) {
        try {
            rabbitTemplate.convertAndSend(exchange, routingKey, message);
            log.info("Notification queued type={} recipient={}", message.type(), message.recipientEmail());
        } catch (Exception e) {
            log.error("Failed to queue notification type={} recipient={}: {}", message.type(), message.recipientEmail(), e.getMessage());
        }
    }
}
