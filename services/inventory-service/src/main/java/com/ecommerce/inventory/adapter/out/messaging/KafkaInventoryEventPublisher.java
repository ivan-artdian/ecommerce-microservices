package com.ecommerce.inventory.adapter.out.messaging;

import com.ecommerce.events.inventory.StockReleasedEvent;
import com.ecommerce.events.inventory.StockReservationFailedEvent;
import com.ecommerce.events.inventory.StockReservedEvent;
import com.ecommerce.inventory.application.port.out.InventoryEventPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class KafkaInventoryEventPublisher implements InventoryEventPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final InventoryEventMapper mapper;

    @Override
    public void publishStockReserved(String orderId, String userId, BigDecimal totalAmount,
                                     List<ReservedItem> items) {
        var event = new StockReservedEvent(
                UUID.randomUUID().toString(),
                orderId,
                userId,
                totalAmount,
                items.stream().map(mapper::toReservedItem).toList(),
                Instant.now()
        );
        kafkaTemplate.send("stock.reserved", orderId, event);
    }

    @Override
    public void publishStockReservationFailed(String orderId, String productId, String reason) {
        var event = new StockReservationFailedEvent(
                UUID.randomUUID().toString(), orderId, productId, reason, Instant.now()
        );
        kafkaTemplate.send("stock.reservation.failed", orderId, event);
    }

    @Override
    public void publishStockReleased(String orderId, List<ReleasedItem> items) {
        var event = new StockReleasedEvent(
                UUID.randomUUID().toString(), orderId,
                items.stream().map(mapper::toReleasedItem).toList(),
                Instant.now()
        );
        kafkaTemplate.send("stock.released", orderId, event);
    }
}
