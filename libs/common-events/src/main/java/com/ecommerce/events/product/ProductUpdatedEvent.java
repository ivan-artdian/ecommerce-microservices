package com.ecommerce.events.product;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record ProductUpdatedEvent(
        String eventId,
        String productId,
        String name,
        String description,
        BigDecimal price,
        String category,
        List<String> tags,
        boolean active,
        Instant occurredAt
) {}
