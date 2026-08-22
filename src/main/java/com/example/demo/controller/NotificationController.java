package com.example.demo.controller;

import com.example.demo.dto.EmergencyNotificationSendResponse;
import com.example.demo.entity.Notification;
import com.example.demo.service.EmergencyNotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class NotificationController {

    private final EmergencyNotificationService notificationService;

    public NotificationController(EmergencyNotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @PostMapping("/emergencies/{emergencyId}/notifications/send")
    public ResponseEntity<EmergencyNotificationSendResponse> sendNotifications(
            Authentication authentication,
            @PathVariable Long emergencyId) {

        EmergencyNotificationSendResponse response = notificationService.sendEmergencyNotifications(
                authentication.getName(),
                emergencyId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/emergencies/{emergencyId}/notifications")
    public ResponseEntity<List<Notification>> getNotificationsByEmergency(
            Authentication authentication,
            @PathVariable Long emergencyId) {

        List<Notification> notifications = notificationService.getNotificationsByEmergency(
                authentication.getName(),
                emergencyId);
        return ResponseEntity.ok(notifications);
    }

    @PatchMapping("/notifications/{notificationId}/read")
    public ResponseEntity<Notification> markAsRead(
            Authentication authentication,
            @PathVariable Long notificationId) {

        Notification notification = notificationService.markAsRead(
                authentication.getName(),
                notificationId);
        return ResponseEntity.ok(notification);
    }
}
