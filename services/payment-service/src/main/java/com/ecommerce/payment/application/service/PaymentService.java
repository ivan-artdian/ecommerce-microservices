package com.ecommerce.payment.application.service;

import com.ecommerce.payment.application.port.in.ProcessPaymentUseCase;
import com.ecommerce.payment.application.port.out.IdempotencyRepository;
import com.ecommerce.payment.application.port.out.PaymentEventPublisher;
import com.ecommerce.payment.application.port.out.PaymentRepository;
import com.ecommerce.payment.domain.model.IdempotencyRecord;
import com.ecommerce.payment.domain.model.Payment;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService implements ProcessPaymentUseCase {

    private final PaymentRepository paymentRepository;
    private final IdempotencyRepository idempotencyRepository;
    private final PaymentEventPublisher eventPublisher;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public Payment processPayment(Command command) {
        // Idempotency check — return cached response if same key seen before
        return idempotencyRepository.findByKey(command.idempotencyKey())
                .map(record -> {
                    log.info("Duplicate payment request idempotencyKey={}", command.idempotencyKey());
                    return paymentRepository.findById(record.paymentId()).orElseThrow();
                })
                .orElseGet(() -> doProcessPayment(command));
    }

    private Payment doProcessPayment(Command command) {
        Payment payment = Payment.create(
                UUID.randomUUID().toString(),
                command.orderId(),
                command.userId(),
                command.amount());

        // Simulate payment gateway call (in real system: call Stripe/PayPal/etc.)
        boolean success = simulatePaymentGateway(payment);

        if (success) {
            payment.process();
            eventPublisher.publishPaymentProcessed(payment);
        } else {
            payment.fail("Payment gateway declined");
            eventPublisher.publishPaymentFailed(payment);
        }

        Payment saved = paymentRepository.save(payment);

        // Store idempotency record for future duplicate detection
        try {
            String responseBody = objectMapper.writeValueAsString(saved.getId());
            idempotencyRepository.save(new IdempotencyRecord(
                    command.idempotencyKey(), saved.getId(), responseBody, Instant.now()));
        } catch (JsonProcessingException e) {
            log.warn("Failed to serialize idempotency response for paymentId={}", saved.getId());
        }

        return saved;
    }

    private boolean simulatePaymentGateway(Payment payment) {
        // Amounts ending in .99 simulate failure for testing compensating transactions
        return !payment.getAmount().toPlainString().endsWith(".99");
    }
}
