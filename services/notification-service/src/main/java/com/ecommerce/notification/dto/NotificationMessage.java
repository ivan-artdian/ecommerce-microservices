package com.ecommerce.notification.dto;

public record NotificationMessage(
        String recipientEmail,
        String subject,
        String body,
        String type
) {}
