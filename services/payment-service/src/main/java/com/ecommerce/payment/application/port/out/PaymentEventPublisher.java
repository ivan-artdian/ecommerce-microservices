package com.ecommerce.payment.application.port.out;

import com.ecommerce.payment.domain.model.Payment;

public interface PaymentEventPublisher {
    void publishPaymentProcessed(Payment payment);
    void publishPaymentFailed(Payment payment);
}
