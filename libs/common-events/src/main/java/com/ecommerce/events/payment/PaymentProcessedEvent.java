package com.ecommerce.events.payment;

import java.math.BigDecimal;
import java.time.Instant;

public record PaymentProcessedEvent(
        String eventId,
        String orderId,
        String paymentId,
        String userId,
        BigDecimal amount,
        String paymentMethod,
        Instant occurredAt
) {}
