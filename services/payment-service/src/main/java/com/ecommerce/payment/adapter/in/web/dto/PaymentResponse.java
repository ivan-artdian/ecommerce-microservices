package com.ecommerce.payment.adapter.in.web.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record PaymentResponse(
        String id,
        String orderId,
        String userId,
        BigDecimal amount,
        String status,
        String failureReason,
        Instant createdAt
) {}
