package com.ecommerce.product.adapter.in.web.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record ProductResponse(
        String id,
        String name,
        String description,
        BigDecimal price,
        String category,
        List<String> tags,
        boolean active,
        Instant createdAt,
        Instant updatedAt
) {}
