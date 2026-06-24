package com.ecommerce.notification.messaging;

import com.ecommerce.notification.dto.NotificationMessage;
import com.ecommerce.notification.service.EmailNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationConsumer {

    private final EmailNotificationService emailNotificationService;

    @RabbitListener(queues = "${notification.queues.email:notification.email}")
    public void onEmailNotification(NotificationMessage message) {
        log.info("Received email notification type={} recipient={}", message.type(), message.recipientEmail());
        emailNotificationService.send(message);
    }

    @RabbitListener(queues = "${notification.queues.push:notification.push}")
    public void onPushNotification(NotificationMessage message) {
        log.info("Received push notification type={} recipient={} — push not implemented, logging only",
                message.type(), message.recipientEmail());
    }
}
