package com.example.notificationservice.controller;

import com.example.notificationservice.dto.EmailRequestDto;
import com.example.notificationservice.dto.EmailResponseDto;
import com.example.notificationservice.service.EmailService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationControllerTest {

    @Mock
    private EmailService emailService;

    @InjectMocks
    private NotificationController notificationController;

    @Test
    void sendEmail_WithCreateType_ShouldCallCreationEmail() {
        EmailRequestDto request = new EmailRequestDto("test@example.com", "create");

        EmailResponseDto response = notificationController.sendEmail(request);

        verify(emailService, times(1)).sendAccountCreationEmail("test@example.com");
        verify(emailService, never()).sendAccountDeletionEmail(anyString());
        assertEquals("Email sent to test@example.com", response.getMessage());
    }

    @Test
    void sendEmail_WithDeleteType_ShouldCallDeletionEmail() {
        EmailRequestDto request = new EmailRequestDto("test@example.com", "delete");

        EmailResponseDto response = notificationController.sendEmail(request);

        verify(emailService, times(1)).sendAccountDeletionEmail("test@example.com");
        verify(emailService, never()).sendAccountCreationEmail(anyString());
        assertEquals("Email sent to test@example.com", response.getMessage());
    }

    @Test
    void sendEmail_WithInvalidType_ShouldThrowException() {
        EmailRequestDto request = new EmailRequestDto("test@example.com", "invalid");

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            notificationController.sendEmail(request);
        });

        assertEquals("Invalid type. Use 'create' or 'delete'", exception.getMessage());
        verify(emailService, never()).sendAccountCreationEmail(anyString());
        verify(emailService, never()).sendAccountDeletionEmail(anyString());
    }

    @Test
    void sendEmail_WithUpperCaseType_ShouldWork() {
        EmailRequestDto request = new EmailRequestDto("test@example.com", "CREATE");

        EmailResponseDto response = notificationController.sendEmail(request);

        verify(emailService, times(1)).sendAccountCreationEmail("test@example.com");
        assertEquals("Email sent to test@example.com", response.getMessage());
    }
}