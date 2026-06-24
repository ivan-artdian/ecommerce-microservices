package com.ecommerce.review.adapter.in.web.dto;

import java.time.Instant;

public record ReviewResponse(
        String id,
        String productId,
        String userId,
        String userName,
        int rating,
        String comment,
        Instant createdAt
) {}
