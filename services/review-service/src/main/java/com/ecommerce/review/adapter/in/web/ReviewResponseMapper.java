package com.ecommerce.review.adapter.in.web;

import com.ecommerce.review.adapter.in.web.dto.RatingSummaryResponse;
import com.ecommerce.review.adapter.in.web.dto.ReviewResponse;
import com.ecommerce.review.domain.model.ProductRatingSummary;
import com.ecommerce.review.domain.model.Review;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ReviewResponseMapper {

    ReviewResponse toResponse(Review review);

    @Mapping(target = "averageRating", expression = "java(summary.getAverageRating())")
    RatingSummaryResponse toResponse(ProductRatingSummary summary);
}
