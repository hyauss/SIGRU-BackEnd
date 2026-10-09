package br.mackenzie.it.smarcities.ambulancemonitor.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

import br.mackenzie.it.smarcities.ambulancemonitor.repository.AmbulanceRepository;
import br.mackenzie.it.smarcities.ambulancemonitor.service.TokenService;
import br.mackenzie.it.smarcities.ambulancemonitor.websocket.AmbulanceHandshakeInterceptor;
import br.mackenzie.it.smarcities.ambulancemonitor.websocket.AmbulanceWebSocketHandler;
import br.mackenzie.it.smarcities.ambulancemonitor.websocket.CruHandshakeInterceptor;
import br.mackenzie.it.smarcities.ambulancemonitor.websocket.CruWebSocketHandler;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private final AmbulanceWebSocketHandler handler;
    private final CruWebSocketHandler cruHandler;
    private final TokenService tokenService;
    private final AmbulanceRepository ambulanceRepository;

    public WebSocketConfig(
            AmbulanceWebSocketHandler handler,
            CruWebSocketHandler cruHandler,
            TokenService tokenService,
            AmbulanceRepository ambulanceRepository) {

        this.handler = handler;
        this.cruHandler = cruHandler;
        this.tokenService = tokenService;
        this.ambulanceRepository = ambulanceRepository;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {

        // WebSocket das ambulâncias (existente)
        registry
                .addHandler(handler, "/ws/ambulance/{placa}")
                .addInterceptors(
                        new AmbulanceHandshakeInterceptor(
                                tokenService,
                                ambulanceRepository))
                .setAllowedOrigins("*");

        // WebSocket da CRU (Médico Regulador e Rádio Operador)
        registry
                .addHandler(cruHandler, "/ws/cru")
                .addInterceptors(new CruHandshakeInterceptor(tokenService))
                .setAllowedOrigins("*");
    }
}
