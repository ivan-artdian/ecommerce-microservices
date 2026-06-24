package com.ecommerce.payment.adapter.out.messaging;

import com.ecommerce.events.payment.PaymentFailedEvent;
import com.ecommerce.events.payment.PaymentProcessedEvent;
import com.ecommerce.payment.application.port.out.PaymentEventPublisher;
import com.ecommerce.payment.domain.model.Payment;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class KafkaPaymentEventPublisher implements PaymentEventPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Override
    public void publishPaymentProcessed(Payment payment) {
        var event = new PaymentProcessedEvent(
                UUID.randomUUID().toString(),
                payment.getOrderId(),
                payment.getId(),
                payment.getUserId(),
                payment.getAmount(),
                "SIMULATED",
                Instant.now()
        );
        kafkaTemplate.send("payment.processed", payment.getOrderId(), event);
        log.info("Published PaymentProcessedEvent orderId={}", payment.getOrderId());
    }

    @Override
    public void publishPaymentFailed(Payment payment) {
        var event = new PaymentFailedEvent(
                UUID.randomUUID().toString(),
                payment.getOrderId(),
                payment.getUserId(),
                payment.getAmount(),
                payment.getFailureReason(),
                Instant.now()
        );
        kafkaTemplate.send("payment.failed", payment.getOrderId(), event);
        log.info("Published PaymentFailedEvent orderId={}", payment.getOrderId());
    }
}
