package com.example.demo.service;

import com.example.demo.entity.Notification;
import java.util.List;

public interface NotificationService {
    Notification create(Notification entity);
    Notification getById(Long id);
    List<Notification> getAll();
    Notification update(Long id, Notification entity);
    void delete(Long id);
}
