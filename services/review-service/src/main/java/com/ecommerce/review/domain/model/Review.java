package com.ecommerce.review.domain.model;

import com.ecommerce.review.domain.exception.ReviewException;

import java.time.Instant;

public class Review {

    private final String id;
    private final String productId;
    private final String userId;
    private final String userName;
    private int rating;
    private String comment;
    private final Instant createdAt;
    private Instant updatedAt;

    public Review(String id, String productId, String userId, String userName,
                  int rating, String comment, Instant createdAt, Instant updatedAt) {
        validateRating(rating);
        this.id = id;
        this.productId = productId;
        this.userId = userId;
        this.userName = userName;
        this.rating = rating;
        this.comment = comment;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public void updateContent(int rating, String comment) {
        validateRating(rating);
        this.rating = rating;
        this.comment = comment;
        this.updatedAt = Instant.now();
    }

    private void validateRating(int rating) {
        if (rating < 1 || rating > 5) {
            throw new ReviewException("Rating must be between 1 and 5, got: " + rating);
        }
    }

    public String getId() { return id; }
    public String getProductId() { return productId; }
    public String getUserId() { return userId; }
    public String getUserName() { return userName; }
    public int getRating() { return rating; }
    public String getComment() { return comment; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
