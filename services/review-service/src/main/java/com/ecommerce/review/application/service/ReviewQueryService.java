package com.ecommerce.review.application.service;

import com.ecommerce.review.application.port.in.GetReviewsQuery;
import com.ecommerce.review.application.port.out.RatingSummaryRepository;
import com.ecommerce.review.application.port.out.ReviewRepository;
import com.ecommerce.review.domain.model.ProductRatingSummary;
import com.ecommerce.review.domain.model.Review;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ReviewQueryService implements GetReviewsQuery {

    private final ReviewRepository reviewRepository;
    private final RatingSummaryRepository ratingSummaryRepository;

    @Override
    public Page<Review> getReviewsByProduct(String productId, Pageable pageable) {
        return reviewRepository.findByProductId(productId, pageable);
    }

    @Override
    public Optional<ProductRatingSummary> getRatingSummary(String productId) {
        return ratingSummaryRepository.findByProductId(productId);
    }
}
