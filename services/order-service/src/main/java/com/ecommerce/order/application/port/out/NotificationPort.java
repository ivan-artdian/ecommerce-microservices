package com.ecommerce.order.application.port.out;

public interface NotificationPort {
    void sendOrderConfirmed(String email, String orderId, String total);
    void sendPaymentFailed(String email, String orderId, String reason);
    void sendOrderCancelled(String email, String orderId, String reason);
    void sendShipmentDispatched(String email, String orderId);
    void sendOrderDelivered(String email, String orderId);
}
