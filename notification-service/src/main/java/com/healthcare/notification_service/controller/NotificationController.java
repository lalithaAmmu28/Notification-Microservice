package com.healthcare.notification_service.controller;

import com.healthcare.notification_service.dto.DoctorAssignedEvent;
import com.healthcare.notification_service.model.Notification;
import com.healthcare.notification_service.repository.NotificationRepository;
import com.healthcare.notification_service.service.NotificationService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationRepository repo;
    private final NotificationService notificationService;

    public NotificationController(NotificationRepository repo, NotificationService notificationService) {
        this.repo = repo;
        this.notificationService = notificationService;
    }

    @GetMapping
    public List<Notification> all() {
        return repo.findAll();
    }

    // test endpoint: send manual mail
    @PostMapping("/send-test")
    public String sendTest(@RequestParam String email,
                           @RequestParam String subject,
                           @RequestParam String body) {
        notificationService.createAndSend(email, email, subject, body, "TEST");
        return "Test email sent via NotificationService";
    }

    // endpoint to publish DoctorAssignedEvent to RabbitMQ
    @PostMapping("/publish-doctor-assigned")
    public String publishDoctorAssigned(@RequestBody DoctorAssignedEvent event) {
        notificationService.publishDoctorAssignedEvent(event);
        return "DoctorAssignedEvent published to RabbitMQ";
    }
}
