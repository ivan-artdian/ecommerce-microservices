package com.ecommerce.order.adapter.out.persistence;

import com.ecommerce.order.adapter.out.persistence.entity.OutboxEntity;
import com.ecommerce.order.application.port.out.OutboxRepository;
import com.ecommerce.order.domain.model.OutboxMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

@Component
@RequiredArgsConstructor
class OutboxPersistenceAdapter implements OutboxRepository {

    private final JpaOutboxRepository jpaOutboxRepository;

    @Override
    public void save(OutboxMessage message) {
        OutboxEntity entity = new OutboxEntity();
        entity.setId(message.getId());
        entity.setAggregateId(message.getAggregateId());
        entity.setAggregateType(message.getAggregateType());
        entity.setEventType(message.getEventType());
        entity.setPayload(message.getPayload());
        entity.setTopic(message.getTopic());
        entity.setProcessed(false);
        entity.setRetryCount(0);
        entity.setCreatedAt(message.getCreatedAt());
        jpaOutboxRepository.save(entity);
    }

    @Override
    public List<OutboxMessage> findUnprocessedBatch(int limit) {
        return jpaOutboxRepository.findUnprocessed(PageRequest.of(0, limit)).stream()
                .map(e -> new OutboxMessage(
                        e.getId(),
                        e.getAggregateId(),
                        e.getAggregateType(),
                        e.getEventType(),
                        e.getPayload(),
                        e.getTopic(),
                        e.isProcessed(),
                        e.getRetryCount(),
                        e.getCreatedAt(),
                        e.getProcessedAt()))
                .toList();
    }

    @Override
    public void markProcessed(String messageId) {
        jpaOutboxRepository.markProcessed(messageId, Instant.now());
    }

    @Override
    public void incrementRetry(String messageId) {
        jpaOutboxRepository.incrementRetry(messageId);
    }
}
