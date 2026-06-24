package com.ecommerce.events.review;

import java.time.Instant;

public record ReviewCreatedEvent(
        String eventId,
        String reviewId,
        String productId,
        String userId,
        int rating,
        String comment,
        Instant occurredAt
) {}
