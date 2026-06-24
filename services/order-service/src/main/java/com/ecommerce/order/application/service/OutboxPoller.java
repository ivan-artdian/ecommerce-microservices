package com.ecommerce.order.application.service;

import com.ecommerce.order.application.port.out.OutboxRepository;
import com.ecommerce.order.domain.model.OutboxMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Outbox pattern poller.
 * Runs every 500ms, reads unprocessed outbox messages, publishes to Kafka.
 * Max 3 retries before giving up (dead-letter handling can be added).
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class OutboxPoller {

    private static final int BATCH_SIZE = 50;
    private static final int MAX_RETRIES = 3;

    private final OutboxRepository outboxRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;

    @Scheduled(fixedDelay = 500)
    @Transactional
    public void poll() {
        List<OutboxMessage> messages = outboxRepository.findUnprocessedBatch(BATCH_SIZE);
        if (messages.isEmpty()) return;

        for (OutboxMessage msg : messages) {
            if (msg.getRetryCount() >= MAX_RETRIES) {
                log.error("Outbox message exceeded max retries, skipping: id={} aggregateId={}",
                        msg.getId(), msg.getAggregateId());
                outboxRepository.markProcessed(msg.getId());
                continue;
            }

            try {
                kafkaTemplate.send(msg.getTopic(), msg.getAggregateId(), msg.getPayload())
                        .get(); // blocking for reliability
                outboxRepository.markProcessed(msg.getId());
                log.debug("Outbox published: topic={} aggregateId={}", msg.getTopic(), msg.getAggregateId());
            } catch (Exception e) {
                log.warn("Outbox publish failed, incrementing retry: id={} error={}",
                        msg.getId(), e.getMessage());
                outboxRepository.incrementRetry(msg.getId());
            }
        }
    }
}
