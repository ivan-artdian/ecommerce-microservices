package com.ecommerce.events.payment;

import java.math.BigDecimal;
import java.time.Instant;

public record PaymentFailedEvent(
        String eventId,
        String orderId,
        String userId,
        BigDecimal amount,
        String reason,
        Instant occurredAt
) {}
