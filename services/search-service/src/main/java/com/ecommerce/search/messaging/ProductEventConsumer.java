package com.ecommerce.search.messaging;

import com.ecommerce.events.product.ProductUpdatedEvent;
import com.ecommerce.search.entity.ProductIndex;
import com.ecommerce.search.service.ProductSearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class ProductEventConsumer {

    private final ProductSearchService productSearchService;

    @KafkaListener(
            topics = "product.updated",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void onProductUpdated(@Payload ProductUpdatedEvent event,
                                  @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
                                  @Header(KafkaHeaders.OFFSET) long offset) {
        log.info("Received ProductUpdatedEvent productId={} partition={} offset={}",
                event.productId(), partition, offset);

        if (!event.active()) {
            productSearchService.removeProduct(event.productId());
            return;
        }

        ProductIndex index = ProductIndex.builder()
                .id(event.productId())
                .name(event.name())
                .description(event.description())
                .price(event.price())
                .category(event.category())
                .tags(event.tags())
                .active(event.active())
                .updatedAt(event.occurredAt())
                .build();

        productSearchService.indexProduct(index);
    }
}
