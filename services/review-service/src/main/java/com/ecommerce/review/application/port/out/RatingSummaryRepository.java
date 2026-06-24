package com.ecommerce.review.application.port.out;

import com.ecommerce.review.domain.model.ProductRatingSummary;

import java.util.Optional;

public interface RatingSummaryRepository {
    Optional<ProductRatingSummary> findByProductId(String productId);
    void save(ProductRatingSummary summary);
}
