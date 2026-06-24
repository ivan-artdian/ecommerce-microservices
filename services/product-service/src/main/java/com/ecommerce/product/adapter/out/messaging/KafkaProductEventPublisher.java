package com.ecommerce.product.adapter.out.messaging;

import com.ecommerce.events.product.ProductUpdatedEvent;
import com.ecommerce.product.application.port.out.ProductEventPublisher;
import com.ecommerce.product.domain.event.ProductCreatedDomainEvent;
import com.ecommerce.product.domain.event.ProductDomainEvent;
import com.ecommerce.product.domain.event.ProductUpdatedDomainEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class KafkaProductEventPublisher implements ProductEventPublisher {

    private static final String TOPIC = "product.updated";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Override
    public void publish(ProductDomainEvent event) {
        ProductUpdatedEvent kafkaEvent = switch (event) {
            case ProductCreatedDomainEvent e -> new ProductUpdatedEvent(
                    UUID.randomUUID().toString(), e.productId(), e.name(),
                    e.description(), e.price(), e.category(), e.tags(), true, e.occurredAt()
            );
            case ProductUpdatedDomainEvent e -> new ProductUpdatedEvent(
                    UUID.randomUUID().toString(), e.productId(), e.name(),
                    e.description(), e.price(), e.category(), e.tags(), e.active(), e.occurredAt()
            );
        };

        kafkaTemplate.send(TOPIC, kafkaEvent.productId(), kafkaEvent)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Failed to publish product event for productId={}", kafkaEvent.productId(), ex);
                    } else {
                        log.debug("Published product event: productId={}", kafkaEvent.productId());
                    }
                });
    }
}
