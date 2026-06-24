package com.ecommerce.review.adapter.out.persistence;

import com.ecommerce.review.adapter.out.persistence.document.RatingSummaryDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

interface SpringDataRatingSummaryRepository extends MongoRepository<RatingSummaryDocument, String> {}
