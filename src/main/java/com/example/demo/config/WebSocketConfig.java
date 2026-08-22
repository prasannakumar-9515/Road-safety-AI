package com.example.demo.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    private final WebSocketSecurityInterceptor webSocketSecurityInterceptor;

    public WebSocketConfig(WebSocketSecurityInterceptor webSocketSecurityInterceptor) {
        this.webSocketSecurityInterceptor = webSocketSecurityInterceptor;
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        // Enforce prefix patterns for subscriptions and destinations
        config.enableSimpleBroker("/topic", "/queue");
        config.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // STOMP connection endpoint
        registry.addEndpoint("/ws")
                .setAllowedOriginPatterns("*"); // Configure CORS allowed origins *
    }

    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {
        // Inject security JWT interceptor on incoming frames
        registration.interceptors(webSocketSecurityInterceptor);
    }
}
