package com.ecommerce.review.application.port.out;

import com.ecommerce.review.domain.model.Review;

public interface ReviewEventPublisher {
    void publishReviewCreated(Review review);
}
