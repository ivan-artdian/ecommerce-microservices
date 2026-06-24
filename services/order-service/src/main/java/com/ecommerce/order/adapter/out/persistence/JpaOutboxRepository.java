package com.ecommerce.order.adapter.out.persistence;

import com.ecommerce.order.adapter.out.persistence.entity.OutboxEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

interface JpaOutboxRepository extends JpaRepository<OutboxEntity, String> {

    @Query("SELECT o FROM OutboxEntity o WHERE o.processed = false ORDER BY o.createdAt ASC")
    List<OutboxEntity> findUnprocessed(Pageable pageable);

    @Modifying
    @Query("UPDATE OutboxEntity o SET o.processed = true, o.processedAt = :now WHERE o.id = :id")
    void markProcessed(@Param("id") String id, @Param("now") Instant now);

    @Modifying
    @Query("UPDATE OutboxEntity o SET o.retryCount = o.retryCount + 1 WHERE o.id = :id")
    void incrementRetry(@Param("id") String id);
}
