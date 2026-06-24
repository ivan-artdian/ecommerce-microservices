package com.ecommerce.order.adapter.in.web.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderResponse(
        String id,
        String userId,
        String status,
        String shippingAddress,
        List<OrderItemResponse> items,
        BigDecimal totalAmount,
        Instant createdAt
) {
    public record OrderItemResponse(
            String productId,
            String productName,
            int quantity,
            BigDecimal unitPrice,
            BigDecimal subtotal
    ) {}
}
