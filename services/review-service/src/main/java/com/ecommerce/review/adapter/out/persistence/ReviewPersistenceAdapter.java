package com.ecommerce.review.adapter.out.persistence;

import com.ecommerce.review.application.port.out.RatingSummaryRepository;
import com.ecommerce.review.application.port.out.ReviewRepository;
import com.ecommerce.review.domain.model.ProductRatingSummary;
import com.ecommerce.review.domain.model.Review;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
class ReviewPersistenceAdapter implements ReviewRepository, RatingSummaryRepository {

    private final SpringDataReviewRepository reviewRepo;
    private final SpringDataRatingSummaryRepository summaryRepo;
    private final ReviewMapper mapper;

    @Override
    public Review save(Review review) {
        return mapper.toDomain(reviewRepo.save(mapper.toDocument(review)));
    }

    @Override
    public Page<Review> findByProductId(String productId, Pageable pageable) {
        return reviewRepo.findByProductId(productId, pageable).map(mapper::toDomain);
    }

    @Override
    public Optional<ProductRatingSummary> findByProductId(String productId) {
        return summaryRepo.findById(productId).map(mapper::toDomain);
    }

    @Override
    public void save(ProductRatingSummary summary) {
        summaryRepo.save(mapper.toDocument(summary));
    }
}
