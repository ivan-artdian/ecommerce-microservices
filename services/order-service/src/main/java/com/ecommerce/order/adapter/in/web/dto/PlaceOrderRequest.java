package com.ecommerce.order.adapter.in.web.dto;

import jakarta.validation.constraints.NotBlank;

public record PlaceOrderRequest(
        @NotBlank String shippingAddress
) {}
