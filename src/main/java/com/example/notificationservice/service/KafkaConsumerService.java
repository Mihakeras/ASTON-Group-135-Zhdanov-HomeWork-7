package com.example.notificationservice.service;

import com.example.notificationservice.dto.UserEventDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class KafkaConsumerService {

    private final EmailService emailService;

    // Конструктор для инжекции
    public KafkaConsumerService(EmailService emailService) {
        this.emailService = emailService;
    }

    @KafkaListener(topics = "user-events", groupId = "notification-group")
    public void listen(UserEventDto event) {
        log.info("Received event: {} for {}", event.getOperation(), event.getEmail());

        if ("CREATE".equalsIgnoreCase(event.getOperation())) {
            emailService.sendAccountCreationEmail(event.getEmail());
        } else if ("DELETE".equalsIgnoreCase(event.getOperation())) {
            emailService.sendAccountDeletionEmail(event.getEmail());
        } else {
            log.warn("Unknown operation: {}", event.getOperation());
        }
    }
}