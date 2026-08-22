package com.example.demo.provider.impl;

import com.example.demo.dto.PushSendResult;
import com.example.demo.provider.PushNotificationProvider;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.FirebaseMessagingException;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.Notification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

@Service
public class FirebasePushNotificationProvider implements PushNotificationProvider {
    private static final Logger log = LoggerFactory.getLogger(FirebasePushNotificationProvider.class);

    private final FirebaseMessaging firebaseMessaging;

    public FirebasePushNotificationProvider(@Autowired(required = false) FirebaseMessaging firebaseMessaging) {
        this.firebaseMessaging = firebaseMessaging;
    }

    @Override
    public PushSendResult send(String deviceToken, String title, String body, Map<String, String> data) {
        if (firebaseMessaging == null) {
            log.warn("FirebaseMessaging is not initialized. Mocking push send for token: {} - Title: {}", deviceToken,
                    title);
            return PushSendResult.builder()
                    .success(true)
                    .providerMessageId("mock-msg-id-" + UUID.randomUUID())
                    .build();
        }

        try {
            Notification notification = Notification.builder()
                    .setTitle(title)
                    .setBody(body)
                    .build();

            Message.Builder builder = Message.builder()
                    .setToken(deviceToken)
                    .setNotification(notification);

            if (data != null && !data.isEmpty()) {
                builder.putAllData(data);
            }

            Message message = builder.build();
            String messageId = firebaseMessaging.send(message);

            log.info("Successfully sent FCM message: {}", messageId);
            return PushSendResult.builder()
                    .success(true)
                    .providerMessageId(messageId)
                    .build();

        } catch (FirebaseMessagingException e) {
            log.error("FCM failed to send notification to token: {}", deviceToken, e);
            String errorCode = e.getMessagingErrorCode() != null ? e.getMessagingErrorCode().name() : "UNKNOWN";
            return PushSendResult.builder()
                    .success(false)
                    .errorCode(errorCode)
                    .errorMessage(e.getMessage())
                    .build();
        } catch (Exception e) {
            log.error("Generic failure sending notification to token: {}", deviceToken, e);
            return PushSendResult.builder()
                    .success(false)
                    .errorCode("INTERNAL_PROVIDER_ERROR")
                    .errorMessage(e.getMessage())
                    .build();
        }
    }
}
