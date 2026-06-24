package com.ecommerce.order.domain.model;

import com.ecommerce.order.domain.exception.InvalidOrderStateException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public class Order {

    private final String id;
    private final String userId;
    private final String userEmail;
    private final List<OrderItem> items;
    private OrderStatus status;
    private final String shippingAddress;
    private final BigDecimal totalAmount;
    private final Instant createdAt;
    private Instant updatedAt;

    public Order(String id, String userId, String userEmail, List<OrderItem> items, OrderStatus status,
                 String shippingAddress, BigDecimal totalAmount,
                 Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.userId = userId;
        this.userEmail = userEmail;
        this.items = items;
        this.status = status;
        this.shippingAddress = shippingAddress;
        this.totalAmount = totalAmount;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public void confirm() {
        if (status != OrderStatus.PENDING) {
            throw new InvalidOrderStateException("Can only confirm PENDING orders, current: " + status);
        }
        status = OrderStatus.CONFIRMED;
        updatedAt = Instant.now();
    }

    public void cancel(String reason) {
        if (status == OrderStatus.SHIPPED || status == OrderStatus.DELIVERED) {
            throw new InvalidOrderStateException("Cannot cancel order in status: " + status);
        }
        status = OrderStatus.CANCELLED;
        updatedAt = Instant.now();
    }

    public void ship() {
        if (status != OrderStatus.CONFIRMED) {
            throw new InvalidOrderStateException("Can only ship a CONFIRMED order, current: " + status);
        }
        status = OrderStatus.SHIPPED;
        updatedAt = Instant.now();
    }

    public void deliver() {
        if (status != OrderStatus.SHIPPED) {
            throw new InvalidOrderStateException("Can only deliver a SHIPPED order, current: " + status);
        }
        status = OrderStatus.DELIVERED;
        updatedAt = Instant.now();
    }

    public void markPaymentFailed() {
        if (status != OrderStatus.PENDING) {
            throw new InvalidOrderStateException("Can only fail payment for PENDING orders");
        }
        status = OrderStatus.PAYMENT_FAILED;
        updatedAt = Instant.now();
    }

    public static Order reconstitute(String id, String userId, String userEmail, OrderStatus status,
                                     String shippingAddress, List<OrderItem> items,
                                     BigDecimal totalAmount, Instant createdAt, Instant updatedAt) {
        return new Order(id, userId, userEmail, items, status, shippingAddress, totalAmount, createdAt, updatedAt);
    }

    public String getId() { return id; }
    public String getUserId() { return userId; }
    public String getUserEmail() { return userEmail; }
    public List<OrderItem> getItems() { return items; }
    public OrderStatus getStatus() { return status; }
    public String getShippingAddress() { return shippingAddress; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
