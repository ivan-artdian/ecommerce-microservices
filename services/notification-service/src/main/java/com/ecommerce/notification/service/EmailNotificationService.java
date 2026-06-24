package com.ecommerce.notification.service;

import com.ecommerce.notification.dto.NotificationMessage;
import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailNotificationService {

    private final JavaMailSender mailSender;

    @Bulkhead(name = "email-sender", type = Bulkhead.Type.THREADPOOL)
    public void send(NotificationMessage message) {
        log.info("Sending email to={} subject={}", message.recipientEmail(), message.subject());

        SimpleMailMessage mail = new SimpleMailMessage();
        mail.setTo(message.recipientEmail());
        mail.setSubject(message.subject());
        mail.setText(message.body());
        mail.setFrom("noreply@ecommerce.com");

        mailSender.send(mail);
        log.info("Email sent to={}", message.recipientEmail());
    }
}
