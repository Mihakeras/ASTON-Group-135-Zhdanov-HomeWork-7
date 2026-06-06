package com.example.notificationservice.controller;

import com.example.notificationservice.dto.EmailRequestDto;
import com.example.notificationservice.dto.EmailResponseDto;
import com.example.notificationservice.service.EmailService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
@Tag(name = "Notification Controller", description = "API для отправки уведомлений на email")
public class NotificationController {

    private final EmailService emailService;

    public NotificationController(EmailService emailService) {
        this.emailService = emailService;
    }

    @PostMapping("/email")
    @Operation(summary = "Отправить email", description = "Отправляет email на указанный адрес (создание или удаление аккаунта)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Email успешно отправлен"),
            @ApiResponse(responseCode = "400", description = "Неверный тип операции (используйте 'create' или 'delete')")
    })
    public EmailResponseDto sendEmail(@RequestBody EmailRequestDto request) {
        if ("create".equalsIgnoreCase(request.getType())) {
            emailService.sendAccountCreationEmail(request.getEmail());
        } else if ("delete".equalsIgnoreCase(request.getType())) {
            emailService.sendAccountDeletionEmail(request.getEmail());
        } else {
            throw new IllegalArgumentException("Invalid type. Use 'create' or 'delete'");
        }
        return new EmailResponseDto("Email sent to " + request.getEmail());
    }
}