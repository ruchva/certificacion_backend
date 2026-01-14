package com.minedu.planificacion.diploma.certificacion_backend.infrastructure.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void configureMessageBroker(@NonNull MessageBrokerRegistry config) {
        // Prefijo para los destinos de mensajes que vienen del servidor al cliente
        // (notificaciones)
        config.enableSimpleBroker("/topic");
        // Prefijo para los destinos de mensajes que vienen del cliente al servidor
        config.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void registerStompEndpoints(@NonNull StompEndpointRegistry registry) {
        // Endpoint para que los clientes se conecten al servidor WebSocket
        registry.addEndpoint("/ws-diplomas")
                .setAllowedOriginPatterns("*") // Permite conexiones de cualquier origen
                .withSockJS(); // Fallback para navegadores que no soportan WebSockets
    }
}
