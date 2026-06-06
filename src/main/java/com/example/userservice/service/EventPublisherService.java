package com.example.userservice.service;

import com.example.userservice.dto.UserEventDto;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class EventPublisherService {

    private static final String TOPIC = "user-events";
    private final KafkaTemplate<String, UserEventDto> kafkaTemplate;

    // Конструктор для инжекции
    public EventPublisherService(KafkaTemplate<String, UserEventDto> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendUserEvent(String operation, String email) {
        UserEventDto event = new UserEventDto(operation, email);
        kafkaTemplate.send(TOPIC, email, event);
        System.out.println("Sent event: " + operation + " for " + email);
    }
}