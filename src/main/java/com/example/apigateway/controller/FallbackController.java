package com.example.apigateway.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
public class FallbackController {

    @RequestMapping("/fallback/users")
    public Mono<String> userServiceFallback() {
        System.out.println("Circuit Breaker activated! User service is down!");
        return Mono.just("Сервис пользователей временно недоступен. Пожалуйста, попробуйте позже.");
    }

    @RequestMapping("/fallback/notifications")
    public Mono<String> notificationServiceFallback() {
        System.out.println("Circuit Breaker activated! Notification service is down!");
        return Mono.just("Сервис уведомлений временно недоступен. Пожалуйста, попробуйте позже.");
    }
}