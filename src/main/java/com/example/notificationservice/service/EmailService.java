package com.example.notificationservice.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class EmailService {

    private final JavaMailSender mailSender;

    // Конструктор для инжекции
    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendAccountCreationEmail(String to) {
        sendEmail(to, "Добро пожаловать!",
                "Здравствуйте! Ваш аккаунт на сайте был успешно создан.");
    }

    public void sendAccountDeletionEmail(String to) {
        sendEmail(to, "Аккаунт удалён",
                "Здравствуйте! Ваш аккаунт был удалён.");
    }

    private void sendEmail(String to, String subject, String text) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject(subject);
        message.setText(text);
        mailSender.send(message);
        log.info("Email sent to {}", to);
    }
}