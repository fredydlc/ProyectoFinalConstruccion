package com.epiis.sportmanager.infrastructure.websocket;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 * Configuracion WebSocket STOMP.
 *
 * <p>Habilita un broker simple en memoria para el topico
 * {@code /topic/partido/{partidoId}} al que el portal publico se
 * suscribe para recibir marcadores en vivo. En una implementacion
 * completa con multiples nodos, el broker se sustituira por un
 * Redis-backed o RabbitMQ STOMP plugin.</p>
 */
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        config.enableSimpleBroker("/topic");
        config.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws-marcador-vivo")
            .setAllowedOriginPatterns("*")
            .withSockJS();
    }
}
