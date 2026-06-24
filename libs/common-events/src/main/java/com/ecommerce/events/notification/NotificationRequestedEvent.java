package com.ecommerce.events.notification;

import java.time.Instant;
import java.util.Map;

public record NotificationRequestedEvent(
        String eventId,
        String userId,
        String recipientEmail,
        NotificationType type,
        String subject,
        Map<String, String> templateVariables,
        Instant occurredAt
) {
    public enum NotificationType {
        ORDER_CONFIRMED,
        ORDER_CANCELLED,
        PAYMENT_SUCCESS,
        PAYMENT_FAILED,
        SHIPMENT_DISPATCHED
    }
}
