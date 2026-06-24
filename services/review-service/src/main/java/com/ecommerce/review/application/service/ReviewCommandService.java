package com.ecommerce.review.application.service;

import com.ecommerce.review.application.port.in.CreateReviewUseCase;
import com.ecommerce.review.application.port.out.ReviewEventPublisher;
import com.ecommerce.review.application.port.out.ReviewRepository;
import com.ecommerce.review.domain.model.Review;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReviewCommandService implements CreateReviewUseCase {

    private final ReviewRepository reviewRepository;
    private final ReviewEventPublisher eventPublisher;

    @Override
    public Review createReview(Command command) {
        Review review = new Review(
                UUID.randomUUID().toString(),
                command.productId(),
                command.userId(),
                command.userName(),
                command.rating(),
                command.comment(),
                Instant.now(),
                Instant.now());

        Review saved = reviewRepository.save(review);

        // Publish to Kafka via Spring Cloud Stream — CQRS write side
        eventPublisher.publishReviewCreated(saved);

        log.info("Review created reviewId={} productId={}", saved.getId(), saved.getProductId());
        return saved;
    }
}
