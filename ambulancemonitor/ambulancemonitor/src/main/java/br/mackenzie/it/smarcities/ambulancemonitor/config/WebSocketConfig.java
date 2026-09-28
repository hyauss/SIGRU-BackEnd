package br.mackenzie.it.smarcities.ambulancemonitor.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

import br.mackenzie.it.smarcities.ambulancemonitor.websocket.AmbulanceHandshakeInterceptor;
import br.mackenzie.it.smarcities.ambulancemonitor.websocket.AmbulanceWebSocketHandler;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private final AmbulanceWebSocketHandler handler;

    public WebSocketConfig(AmbulanceWebSocketHandler handler) {
        this.handler = handler;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry
                .addHandler(handler, "/ws/ambulance/{ambulanceId}")
                .addInterceptors(new AmbulanceHandshakeInterceptor())
                .setAllowedOrigins("*");
    }
}