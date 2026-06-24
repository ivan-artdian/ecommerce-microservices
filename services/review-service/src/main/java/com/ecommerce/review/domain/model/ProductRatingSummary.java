package com.ecommerce.review.domain.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class ProductRatingSummary {

    private final String productId;
    private long reviewCount;
    private long ratingSum;

    public ProductRatingSummary(String productId, long reviewCount, long ratingSum) {
        this.productId = productId;
        this.reviewCount = reviewCount;
        this.ratingSum = ratingSum;
    }

    public void addRating(int rating) {
        reviewCount++;
        ratingSum += rating;
    }

    public BigDecimal getAverageRating() {
        if (reviewCount == 0) return BigDecimal.ZERO;
        return BigDecimal.valueOf(ratingSum)
                .divide(BigDecimal.valueOf(reviewCount), 2, RoundingMode.HALF_UP);
    }

    public String getProductId() { return productId; }
    public long getReviewCount() { return reviewCount; }
    public long getRatingSum() { return ratingSum; }
}
