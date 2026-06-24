package com.ecommerce.review.adapter.out.messaging;

import com.ecommerce.events.review.ReviewCreatedEvent;
import com.ecommerce.review.domain.model.Review;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ReviewEventMapper {

    @Mapping(target = "eventId", expression = "java(java.util.UUID.randomUUID().toString())")
    @Mapping(target = "reviewId", source = "id")
    @Mapping(target = "occurredAt", expression = "java(java.time.Instant.now())")
    ReviewCreatedEvent toEvent(Review review);
}
