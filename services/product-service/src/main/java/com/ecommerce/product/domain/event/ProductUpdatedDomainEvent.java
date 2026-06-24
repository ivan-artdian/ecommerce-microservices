package com.ecommerce.product.domain.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record ProductUpdatedDomainEvent(
        String productId,
        String name,
        String description,
        BigDecimal price,
        String category,
        List<String> tags,
        boolean active,
        Instant occurredAt
) implements ProductDomainEvent {}
