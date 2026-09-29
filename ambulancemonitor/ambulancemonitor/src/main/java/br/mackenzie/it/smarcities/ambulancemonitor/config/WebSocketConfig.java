package br.mackenzie.it.smarcities.ambulancemonitor.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

import br.mackenzie.it.smarcities.ambulancemonitor.repository.AmbulanceRepository;
import br.mackenzie.it.smarcities.ambulancemonitor.service.TokenService;
import br.mackenzie.it.smarcities.ambulancemonitor.websocket.AmbulanceHandshakeInterceptor;
import br.mackenzie.it.smarcities.ambulancemonitor.websocket.AmbulanceWebSocketHandler;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private final AmbulanceWebSocketHandler handler;
    private final TokenService tokenService;
    private final AmbulanceRepository ambulanceRepository;

    public WebSocketConfig(
            AmbulanceWebSocketHandler handler,
            TokenService tokenService,
            AmbulanceRepository ambulanceRepository) {
        this.handler = handler;
        this.tokenService = tokenService;
        this.ambulanceRepository = ambulanceRepository;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry
                .addHandler(handler, "/ws/ambulance/{placa}")
                .addInterceptors(
                        new AmbulanceHandshakeInterceptor(
                                tokenService,
                                ambulanceRepository))
                .setAllowedOrigins("*");
    }
}