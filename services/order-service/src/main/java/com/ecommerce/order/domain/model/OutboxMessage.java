package com.ecommerce.order.domain.model;

import java.time.Instant;

/**
 * Transactional Outbox pattern — saved in same DB transaction as the order.
 * A scheduled poller reads unprocessed messages and publishes them to Kafka.
 */
public class OutboxMessage {

    private final String id;
    private final String aggregateId;
    private final String aggregateType;
    private final String eventType;
    private final String payload;
    private final String topic;
    private boolean processed;
    private int retryCount;
    private final Instant createdAt;
    private Instant processedAt;

    public OutboxMessage(String id, String aggregateId, String aggregateType,
                         String eventType, String payload, String topic,
                         boolean processed, int retryCount,
                         Instant createdAt, Instant processedAt) {
        this.id = id;
        this.aggregateId = aggregateId;
        this.aggregateType = aggregateType;
        this.eventType = eventType;
        this.payload = payload;
        this.topic = topic;
        this.processed = processed;
        this.retryCount = retryCount;
        this.createdAt = createdAt;
        this.processedAt = processedAt;
    }

    public void markProcessed() {
        this.processed = true;
        this.processedAt = Instant.now();
    }

    public void incrementRetry() { retryCount++; }

    public String getId() { return id; }
    public String getAggregateId() { return aggregateId; }
    public String getAggregateType() { return aggregateType; }
    public String getEventType() { return eventType; }
    public String getPayload() { return payload; }
    public String getTopic() { return topic; }
    public boolean isProcessed() { return processed; }
    public int getRetryCount() { return retryCount; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getProcessedAt() { return processedAt; }
}
