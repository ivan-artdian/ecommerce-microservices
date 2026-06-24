package com.ecommerce.review.adapter.out.persistence;

import com.ecommerce.review.adapter.out.persistence.document.ReviewDocument;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

interface SpringDataReviewRepository extends MongoRepository<ReviewDocument, String> {
    Page<ReviewDocument> findByProductId(String productId, Pageable pageable);
}
