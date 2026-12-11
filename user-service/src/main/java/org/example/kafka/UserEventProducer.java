package org.example.kafka;

import org.example.dto.UserEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class UserEventProducer {
    private static final String TOPIC = "user-events";
    private final KafkaTemplate<String, UserEvent> kafkaTemplate;

    public UserEventProducer(KafkaTemplate<String, UserEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendUserCreated(String email, String name) {
        kafkaTemplate.send(TOPIC, new UserEvent("CREATED", email, name));
    }

    public void sendUserDeleted(String email) {
        kafkaTemplate.send(TOPIC, new UserEvent("DELETED", email, null));
    }
}