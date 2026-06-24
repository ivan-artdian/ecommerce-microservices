package com.ecommerce.payment.application.port.out;

import com.ecommerce.payment.domain.model.IdempotencyRecord;

import java.util.Optional;

public interface IdempotencyRepository {
    Optional<IdempotencyRecord> findByKey(String key);
    void save(IdempotencyRecord record);
}
