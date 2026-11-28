package org.example.kafka;

import org.example.dto.UserEvent;
import org.example.service.EmailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class UserEventListener {
    private static final Logger log = LoggerFactory.getLogger(UserEventListener.class);
    private final EmailService emailService;

    public UserEventListener(EmailService emailService) {
        this.emailService = emailService;
    }

    @KafkaListener(topics = "user-events", groupId = "notification-group")
    public void handleUserEvent(UserEvent event) {
        log.info("Received event: operation={}, email={}", event.operation(), event.email());
        if ("CREATED".equals(event.operation())) {
            emailService.sendWelcomeEmail(event.email());
        } else if ("DELETED".equals(event.operation())) {
            emailService.sendDeletionEmail(event.email());
        }
    }
}