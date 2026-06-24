package com.ecommerce.review.adapter.in.web.dto;

import java.math.BigDecimal;

public record RatingSummaryResponse(
        String productId,
        long reviewCount,
        BigDecimal averageRating
) {}
