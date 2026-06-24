package com.ecommerce.events.inventory;

import java.time.Instant;

public record StockReservationFailedEvent(
        String eventId,
        String orderId,
        String productId,
        String reason,
        Instant occurredAt
) {}
