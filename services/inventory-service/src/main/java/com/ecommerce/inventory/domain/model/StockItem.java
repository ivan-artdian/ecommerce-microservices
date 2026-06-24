package com.ecommerce.inventory.domain.model;

import java.time.Instant;

public class StockItem {

    private final String productId;
    private int availableQuantity;
    private int reservedQuantity;
    private final Instant createdAt;
    private Instant updatedAt;

    public StockItem(String productId, int availableQuantity, int reservedQuantity,
                     Instant createdAt, Instant updatedAt) {
        this.productId = productId;
        this.availableQuantity = availableQuantity;
        this.reservedQuantity = reservedQuantity;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public boolean canReserve(int quantity) {
        return availableQuantity >= quantity;
    }

    public void reserve(int quantity) {
        if (!canReserve(quantity)) {
            throw new com.ecommerce.inventory.domain.exception.InsufficientStockException(
                "Insufficient stock for productId=%s: available=%d, requested=%d"
                    .formatted(productId, availableQuantity, quantity));
        }
        availableQuantity -= quantity;
        reservedQuantity += quantity;
        updatedAt = Instant.now();
    }

    public void release(int quantity) {
        if (reservedQuantity < quantity) {
            throw new com.ecommerce.inventory.domain.exception.InvalidStockOperationException(
                "Cannot release more than reserved for productId=%s".formatted(productId));
        }
        reservedQuantity -= quantity;
        availableQuantity += quantity;
        updatedAt = Instant.now();
    }

    public void confirmReservation(int quantity) {
        if (reservedQuantity < quantity) {
            throw new com.ecommerce.inventory.domain.exception.InvalidStockOperationException(
                "Cannot confirm more than reserved for productId=%s".formatted(productId));
        }
        reservedQuantity -= quantity;
        updatedAt = Instant.now();
    }

    public void addStock(int quantity) {
        if (quantity <= 0) throw new com.ecommerce.inventory.domain.exception.InvalidQuantityException("Quantity must be positive");
        availableQuantity += quantity;
        updatedAt = Instant.now();
    }

    public void setStock(int quantity) {
        if (quantity < 0) throw new com.ecommerce.inventory.domain.exception.InvalidQuantityException("Stock quantity cannot be negative");
        availableQuantity = quantity;
        updatedAt = Instant.now();
    }

    public static StockItem create(String productId) {
        return new StockItem(productId, 0, 0, Instant.now(), Instant.now());
    }

    public String getProductId() { return productId; }
    public int getAvailableQuantity() { return availableQuantity; }
    public int getReservedQuantity() { return reservedQuantity; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
