package com.ecommerce.review.adapter.out.messaging;

import com.ecommerce.review.application.port.out.ReviewEventPublisher;
import com.ecommerce.review.domain.model.Review;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class StreamBridgeReviewEventPublisher implements ReviewEventPublisher {

    private final StreamBridge streamBridge;
    private final ReviewEventMapper mapper;

    @Override
    public void publishReviewCreated(Review review) {
        boolean sent = streamBridge.send("reviewCreated-out-0", mapper.toEvent(review));
        log.info("Published ReviewCreatedEvent reviewId={} sent={}", review.getId(), sent);
    }
}
