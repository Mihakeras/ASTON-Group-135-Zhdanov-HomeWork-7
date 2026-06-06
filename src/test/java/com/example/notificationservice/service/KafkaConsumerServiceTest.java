package com.example.notificationservice.service;

import com.example.notificationservice.dto.UserEventDto;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class KafkaConsumerServiceTest {

    @Mock
    private EmailService emailService;

    @InjectMocks
    private KafkaConsumerService kafkaConsumerService;

    @Test
    void listen_WhenCreateEvent_ShouldSendCreationEmail() {
        UserEventDto event = new UserEventDto("CREATE", "user@example.com");

        kafkaConsumerService.listen(event);

        verify(emailService, times(1)).sendAccountCreationEmail("user@example.com");
        verify(emailService, never()).sendAccountDeletionEmail(anyString());
    }

    @Test
    void listen_WhenDeleteEvent_ShouldSendDeletionEmail() {
        UserEventDto event = new UserEventDto("DELETE", "user@example.com");

        kafkaConsumerService.listen(event);

        verify(emailService, times(1)).sendAccountDeletionEmail("user@example.com");
        verify(emailService, never()).sendAccountCreationEmail(anyString());
    }

    @Test
    void listen_WhenUnknownOperation_ShouldNotSendAnyEmail() {
        UserEventDto event = new UserEventDto("UNKNOWN", "user@example.com");

        kafkaConsumerService.listen(event);

        verify(emailService, never()).sendAccountCreationEmail(anyString());
        verify(emailService, never()).sendAccountDeletionEmail(anyString());
    }
}