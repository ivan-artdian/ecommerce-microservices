package com.ecommerce.product.domain.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * Pure domain entity — no framework annotations.
 * Business logic lives here (pricing rules, activation rules).
 */
public class Product {

    private final String id;
    private String name;
    private String description;
    private BigDecimal price;
    private String category;
    private List<String> tags;
    private boolean active;
    private final Instant createdAt;
    private Instant updatedAt;

    public Product(String id, String name, String description,
                   BigDecimal price, String category, List<String> tags,
                   boolean active, Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.category = category;
        this.tags = tags;
        this.active = active;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public void updateDetails(String name, String description, BigDecimal price,
                              String category, List<String> tags) {
        if (price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new com.ecommerce.product.domain.exception.InvalidProductDataException("Price must be positive");
        }
        this.name = name;
        this.description = description;
        this.price = price;
        this.category = category;
        this.tags = tags;
        this.updatedAt = Instant.now();
    }

    public void activate() {
        this.active = true;
        this.updatedAt = Instant.now();
    }

    public void deactivate() {
        this.active = false;
        this.updatedAt = Instant.now();
    }

    public long getPriceCents() {
        return price.multiply(BigDecimal.valueOf(100)).longValue();
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public BigDecimal getPrice() { return price; }
    public String getCategory() { return category; }
    public List<String> getTags() { return tags; }
    public boolean isActive() { return active; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
