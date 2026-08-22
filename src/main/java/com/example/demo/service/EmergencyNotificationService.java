package com.example.demo.service;

import com.example.demo.dto.EmergencyNotificationSendResponse;
import com.example.demo.entity.Notification;
import java.util.List;

public interface EmergencyNotificationService {
    EmergencyNotificationSendResponse sendEmergencyNotifications(String userEmail, Long emergencyId);

    List<Notification> getNotificationsByEmergency(String userEmail, Long emergencyId);

    Notification markAsRead(String userEmail, Long notificationId);
}
