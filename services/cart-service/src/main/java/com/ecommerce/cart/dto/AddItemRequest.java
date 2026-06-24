package com.ecommerce.cart.dto;

import jakarta.validation.constraints.*;

public record AddItemRequest(
        @NotBlank String productId,
        @Min(1) int quantity
) {}
