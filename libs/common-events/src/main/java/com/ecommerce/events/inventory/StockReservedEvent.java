package com.ecommerce.events.inventory;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record StockReservedEvent(
        String eventId,
        String orderId,
        String userId,
        BigDecimal totalAmount,
        List<ReservedItem> reservedItems,
        Instant occurredAt
) {
    public record ReservedItem(
            String productId,
            int quantity
    ) {}
}
