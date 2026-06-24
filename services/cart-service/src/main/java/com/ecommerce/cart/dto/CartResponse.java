package com.ecommerce.cart.dto;

import com.ecommerce.cart.entity.Cart;
import com.ecommerce.cart.entity.CartItem;

import java.math.BigDecimal;
import java.util.List;

public record CartResponse(
        String userId,
        List<CartItemDto> items,
        BigDecimal totalPrice,
        int itemCount
) {
    public record CartItemDto(String productId, String productName, int quantity, BigDecimal unitPrice, BigDecimal subtotal) {}

    public static CartResponse from(Cart cart) {
        List<CartItemDto> items = cart.getItems().values().stream()
                .map(i -> new CartItemDto(i.getProductId(), i.getProductName(), i.getQuantity(),
                        i.getUnitPrice(), i.getUnitPrice().multiply(BigDecimal.valueOf(i.getQuantity()))))
                .toList();
        return new CartResponse(cart.getUserId(), items, cart.getTotalPrice(), items.size());
    }
}
