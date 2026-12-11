package org.example.controller;

import org.example.service.EmailService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private final EmailService emailService;

    public NotificationController(EmailService emailService) {
        this.emailService = emailService;
    }

    @PostMapping("/send")
    public ResponseEntity<String> sendEmail(@RequestBody SendEmailRequest request) {
        if ("CREATED".equals(request.operation())) {
            emailService.sendWelcomeEmail(request.email());
        } else if ("DELETED".equals(request.operation())) {
            emailService.sendDeletionEmail(request.email());
        } else {
            return ResponseEntity.badRequest().body("Unknown operation");
        }
        return ResponseEntity.ok("Email sent");
    }

    public record SendEmailRequest(String operation, String email) {}
}