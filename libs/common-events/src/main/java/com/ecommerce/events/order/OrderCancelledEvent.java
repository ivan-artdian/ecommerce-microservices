package com.ecommerce.events.order;

import java.time.Instant;

public record OrderCancelledEvent(
        String eventId,
        String orderId,
        String userId,
        String reason,
        Instant occurredAt
) {}
