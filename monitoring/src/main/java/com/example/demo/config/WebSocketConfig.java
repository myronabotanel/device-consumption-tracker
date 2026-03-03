package com.example.demo.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 * 🔌 WebSocket Configuration pentru Monitoring Service
 *
 * configureaza:
 * 1. STOMP endpoint: /ws (pentru conectare WebSocket)
 * 2. Message broker: /topic (pentru broadcasting către clienti)
 * 3. Application prefix: /app (pentru mesaje de la clienti)
 *
 * IMPORTANT:
 * - STOMP = Simple Text Oriented Messaging Protocol (peste WebSocket)
 * - clientii se abonează la: /topic/device/{deviceId}
 * - clientii primesc: /topic/device/{deviceId}/alert pentru notificari
 */
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        // clientii se vor abona la: /topic/device/{deviceId}
        config.enableSimpleBroker("/topic");

        // prefix mes client -> server
        config.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // endpoint conectare web socket
        registry.addEndpoint("/ws")
                .setAllowedOriginPatterns("*")  // CORS - permite toate originile
                .withSockJS();  // Fallback pentru browsere vechi
    }
}