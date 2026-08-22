package com.example.demo.provider;

import com.example.demo.dto.PushSendResult;
import java.util.Map;

public interface PushNotificationProvider {
    PushSendResult send(
            String deviceToken,
            String title,
            String body,
            Map<String, String> data);
}
