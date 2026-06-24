package com.ecommerce.events.order;

import java.time.Instant;

public record OrderConfirmedEvent(
        String eventId,
        String orderId,
        String userId,
        Instant occurredAt
) {}
