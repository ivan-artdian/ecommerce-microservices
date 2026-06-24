package com.ecommerce.payment.adapter.in.messaging;

import com.ecommerce.events.inventory.StockReservedEvent;
import com.ecommerce.payment.application.port.in.ProcessPaymentUseCase;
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
public class StockReservedEventConsumer {

    private final ProcessPaymentUseCase processPaymentUseCase;

    @KafkaListener(
            topics = "stock.reserved",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void onStockReserved(@Payload StockReservedEvent event,
                                 @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
                                 @Header(KafkaHeaders.OFFSET) long offset) {
        log.info("Received StockReservedEvent orderId={} partition={} offset={}",
                event.orderId(), partition, offset);

        ProcessPaymentUseCase.Command command = new ProcessPaymentUseCase.Command(
                "saga-" + event.orderId(),  // idempotency key from saga correlation
                event.orderId(),
                event.userId(),
                event.totalAmount());

        processPaymentUseCase.processPayment(command);
    }
}
