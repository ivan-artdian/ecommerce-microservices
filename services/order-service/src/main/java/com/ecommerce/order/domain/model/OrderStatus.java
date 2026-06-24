package com.ecommerce.order.domain.model;

public enum OrderStatus {
    PENDING,
    CONFIRMED,
    PAYMENT_FAILED,
    CANCELLED,
    SHIPPED,
    DELIVERED
}
