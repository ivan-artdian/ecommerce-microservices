package com.ecommerce.events.inventory;

import java.time.Instant;
import java.util.List;

public record StockReleasedEvent(
        String eventId,
        String orderId,
        List<ReleasedItem> releasedItems,
        Instant occurredAt
) {
    public record ReleasedItem(
            String productId,
            int quantity
    ) {}
}
