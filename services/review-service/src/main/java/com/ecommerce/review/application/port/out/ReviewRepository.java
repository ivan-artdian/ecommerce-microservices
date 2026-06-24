package com.ecommerce.review.application.port.out;

import com.ecommerce.review.domain.model.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ReviewRepository {
    Review save(Review review);
    Page<Review> findByProductId(String productId, Pageable pageable);
}
