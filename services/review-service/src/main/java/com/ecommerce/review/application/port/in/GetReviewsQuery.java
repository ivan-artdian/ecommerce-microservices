package com.ecommerce.review.application.port.in;

import com.ecommerce.review.domain.model.ProductRatingSummary;
import com.ecommerce.review.domain.model.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface GetReviewsQuery {
    Page<Review> getReviewsByProduct(String productId, Pageable pageable);
    Optional<ProductRatingSummary> getRatingSummary(String productId);
}
