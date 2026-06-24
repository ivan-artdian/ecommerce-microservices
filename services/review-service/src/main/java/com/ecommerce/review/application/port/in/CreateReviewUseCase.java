package com.ecommerce.review.application.port.in;

import com.ecommerce.review.domain.model.Review;

public interface CreateReviewUseCase {

    record Command(
            String productId,
            String userId,
            String userName,
            int rating,
            String comment
    ) {}

    Review createReview(Command command);
}
