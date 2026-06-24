package com.ecommerce.review.adapter.in.messaging;

import com.ecommerce.events.review.ReviewCreatedEvent;
import com.ecommerce.review.application.port.out.RatingSummaryRepository;
import com.ecommerce.review.domain.model.ProductRatingSummary;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.function.Consumer;

/**
 * CQRS read side — Spring Cloud Stream functional Consumer.
 * Consumes ReviewCreatedEvent from Kafka and updates denormalized read model
 * (ProductRatingSummary) in a separate MongoDB collection.
 */
@Configuration
@RequiredArgsConstructor
@Slf4j
public class ReviewReadModelUpdater {

    private final RatingSummaryRepository ratingSummaryRepository;

    @Bean
    public Consumer<ReviewCreatedEvent> reviewCreated() {
        return event -> {
            log.info("Updating read model for productId={} reviewId={}",
                    event.productId(), event.reviewId());

            ProductRatingSummary summary = ratingSummaryRepository
                    .findByProductId(event.productId())
                    .orElseGet(() -> new ProductRatingSummary(event.productId(), 0, 0));

            summary.addRating(event.rating());
            ratingSummaryRepository.save(summary);

            log.info("Rating summary updated productId={} count={} avg={}",
                    event.productId(), summary.getReviewCount(), summary.getAverageRating());
        };
    }
}
