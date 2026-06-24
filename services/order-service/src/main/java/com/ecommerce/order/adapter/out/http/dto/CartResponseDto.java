package com.ecommerce.order.adapter.out.http.dto;

import java.math.BigDecimal;
import java.util.List;

public record CartResponseDto(
        String userId,
        List<CartItemDto> items,
        BigDecimal totalPrice,
        int itemCount
) {
    public record CartItemDto(String productId, String productName, int quantity, BigDecimal unitPrice) {}

    public static CartResponseDto empty(String userId) {
        return new CartResponseDto(userId, List.of(), BigDecimal.ZERO, 0);
    }
}
