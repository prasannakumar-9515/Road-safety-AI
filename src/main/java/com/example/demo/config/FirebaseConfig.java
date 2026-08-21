package com.example.demo.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.messaging.FirebaseMessaging;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.nio.charset.StandardCharsets;

@Configuration
public class FirebaseConfig {
    private static final Logger log = LoggerFactory.getLogger(FirebaseConfig.class);

    @Value("${firebase.project-id:}")
    private String projectId;

    @Value("${firebase.client-email:}")
    private String clientEmail;

    @Value("${firebase.private-key:}")
    private String privateKey;

    @Value("${firebase.credentials-path:}")
    private String credentialsPath;

    @Bean
    public FirebaseApp firebaseApp() {
        try {
            if (!FirebaseApp.getApps().isEmpty()) {
                return FirebaseApp.getInstance();
            }

            FirebaseOptions options = null;

            // 1. Try credentials-path if specified
            if (credentialsPath != null && !credentialsPath.trim().isEmpty()) {
                File credentialsFile = new File(credentialsPath.trim());
                if (credentialsFile.exists()) {
                    options = FirebaseOptions.builder()
                            .setCredentials(GoogleCredentials.fromStream(new FileInputStream(credentialsFile)))
                            .build();
                    log.info("Initialized Firebase using credentials path: {}", credentialsPath);
                } else {
                    log.warn("Firebase credentials path specified but file does not exist: {}", credentialsPath);
                }
            }

            // 2. Try environment variables / service account properties if path failed
            if (options == null && clientEmail != null && !clientEmail.trim().isEmpty()
                    && privateKey != null && !privateKey.trim().isEmpty()) {

                String key = privateKey.trim();
                if (key.startsWith("\"") && key.endsWith("\"")) {
                    key = key.substring(1, key.length() - 1);
                }
                String formattedKey = key.replace("\\n", "\n");
                String serviceAccountJson = buildServiceAccountJson(
                        projectId != null ? projectId.trim() : "",
                        clientEmail.trim(),
                        formattedKey);

                options = FirebaseOptions.builder()
                        .setCredentials(GoogleCredentials.fromStream(
                                new ByteArrayInputStream(serviceAccountJson.getBytes(StandardCharsets.UTF_8))))
                        .build();
                log.info("Initialized Firebase using client email credentials.");
            }

            if (options == null) {
                log.warn("Firebase credentials not configured. Firebase initialization skipped.");
                return null;
            }

            return FirebaseApp.initializeApp(options);
        } catch (Exception e) {
            log.error("Failed to initialize Firebase Admin SDK", e);
            return null;
        }
    }

    @Bean
    public FirebaseMessaging firebaseMessaging(@Autowired(required = false) FirebaseApp firebaseApp) {
        if (firebaseApp == null) {
            log.warn("FirebaseApp Bean is null. FirebaseMessaging will not be initialized.");
            return null;
        }
        return FirebaseMessaging.getInstance(firebaseApp);
    }

    private String buildServiceAccountJson(String projectId, String clientEmail, String privateKey) {
        return String.format(
                "{\n" +
                        "  \"type\": \"service_account\",\n" +
                        "  \"project_id\": \"%s\",\n" +
                        "  \"private_key\": \"%s\",\n" +
                        "  \"client_email\": \"%s\"\n" +
                        "}",
                projectId, privateKey.replace("\n", "\\n"), clientEmail);
    }
}
