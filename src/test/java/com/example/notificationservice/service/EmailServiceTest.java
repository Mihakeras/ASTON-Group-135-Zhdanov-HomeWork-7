package com.example.notificationservice.service;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmailServiceTest {

    @Mock
    private JavaMailSender mailSender;

    @InjectMocks
    private EmailService emailService;

    @Test
    void sendAccountCreationEmail_ShouldSendCorrectMessage() {
        String email = "test@example.com";

        emailService.sendAccountCreationEmail(email);

        ArgumentCaptor<SimpleMailMessage> messageCaptor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender, times(1)).send(messageCaptor.capture());

        SimpleMailMessage sentMessage = messageCaptor.getValue();
        assertEquals(email, sentMessage.getTo()[0]);
        assertEquals("Добро пожаловать!", sentMessage.getSubject());
        assertTrue(sentMessage.getText().contains("аккаунт на сайте был успешно создан"));
    }

    @Test
    void sendAccountDeletionEmail_ShouldSendCorrectMessage() {
        String email = "test@example.com";

        emailService.sendAccountDeletionEmail(email);

        ArgumentCaptor<SimpleMailMessage> messageCaptor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender, times(1)).send(messageCaptor.capture());

        SimpleMailMessage sentMessage = messageCaptor.getValue();
        assertEquals(email, sentMessage.getTo()[0]);
        assertEquals("Аккаунт удалён", sentMessage.getSubject());
        assertTrue(sentMessage.getText().contains("аккаунт был удалён"));
    }
}