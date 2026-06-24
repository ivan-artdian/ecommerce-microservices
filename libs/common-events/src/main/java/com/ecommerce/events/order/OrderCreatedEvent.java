package com.ecommerce.events.order;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderCreatedEvent(
        String eventId,
        String orderId,
        String userId,
        List<OrderItem> items,
        BigDecimal totalAmount,
        String shippingAddress,
        @JsonFormat(shape = JsonFormat.Shape.STRING) Instant occurredAt
) {
    public record OrderItem(
            String productId,
            String productName,
            int quantity,
            BigDecimal unitPrice
    ) {}
}
