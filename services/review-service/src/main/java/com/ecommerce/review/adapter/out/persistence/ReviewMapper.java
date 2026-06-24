package com.ecommerce.review.adapter.out.persistence;

import com.ecommerce.review.adapter.out.persistence.document.RatingSummaryDocument;
import com.ecommerce.review.adapter.out.persistence.document.ReviewDocument;
import com.ecommerce.review.domain.model.ProductRatingSummary;
import com.ecommerce.review.domain.model.Review;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ReviewMapper {

    ReviewDocument toDocument(Review review);

    default Review toDomain(ReviewDocument doc) {
        return new Review(
                doc.getId(), doc.getProductId(), doc.getUserId(), doc.getUserName(),
                doc.getRating(), doc.getComment(), doc.getCreatedAt(), doc.getUpdatedAt());
    }

    RatingSummaryDocument toDocument(ProductRatingSummary summary);

    default ProductRatingSummary toDomain(RatingSummaryDocument doc) {
        return new ProductRatingSummary(doc.getProductId(), doc.getReviewCount(), doc.getRatingSum());
    }
}
