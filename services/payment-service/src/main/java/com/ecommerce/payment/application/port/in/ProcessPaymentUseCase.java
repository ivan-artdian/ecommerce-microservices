package com.ecommerce.payment.application.port.in;

import com.ecommerce.payment.domain.model.Payment;

import java.math.BigDecimal;

public interface ProcessPaymentUseCase {

    record Command(
            String idempotencyKey,
            String orderId,
            String userId,
            BigDecimal amount
    ) {}

    Payment processPayment(Command command);
}
