package com.ecommerce.payment.domain.model;

import com.ecommerce.payment.domain.exception.PaymentException;

import java.math.BigDecimal;
import java.time.Instant;

public class Payment {

    private final String id;
    private final String orderId;
    private final String userId;
    private final BigDecimal amount;
    private PaymentStatus status;
    private String failureReason;
    private final Instant createdAt;
    private Instant updatedAt;

    public Payment(String id, String orderId, String userId, BigDecimal amount,
                   PaymentStatus status, String failureReason,
                   Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.orderId = orderId;
        this.userId = userId;
        this.amount = amount;
        this.status = status;
        this.failureReason = failureReason;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static Payment create(String id, String orderId, String userId, BigDecimal amount) {
        return new Payment(id, orderId, userId, amount, PaymentStatus.PENDING,
                null, Instant.now(), Instant.now());
    }

    public void process() {
        if (status != PaymentStatus.PENDING) {
            throw new PaymentException("Can only process PENDING payments, current: " + status);
        }
        status = PaymentStatus.COMPLETED;
        updatedAt = Instant.now();
    }

    public void fail(String reason) {
        if (status != PaymentStatus.PENDING) {
            throw new PaymentException("Can only fail PENDING payments, current: " + status);
        }
        status = PaymentStatus.FAILED;
        failureReason = reason;
        updatedAt = Instant.now();
    }

    public String getId() { return id; }
    public String getOrderId() { return orderId; }
    public String getUserId() { return userId; }
    public BigDecimal getAmount() { return amount; }
    public PaymentStatus getStatus() { return status; }
    public String getFailureReason() { return failureReason; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
