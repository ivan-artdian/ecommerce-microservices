package com.ecommerce.order.application.port.out;

import com.ecommerce.order.domain.model.OutboxMessage;

import java.util.List;

public interface OutboxRepository {
    void save(OutboxMessage message);
    List<OutboxMessage> findUnprocessedBatch(int limit);
    void markProcessed(String messageId);
    void incrementRetry(String messageId);
}
