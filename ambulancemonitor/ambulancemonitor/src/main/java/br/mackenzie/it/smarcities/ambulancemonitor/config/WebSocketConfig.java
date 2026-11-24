package br.mackenzie.it.smarcities.ambulancemonitor.config;

import java.util.Arrays;

import org.springframework.beans.factory.annotation.Value;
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
    private final String corsAllowedOrigins;

    public WebSocketConfig(
            AmbulanceWebSocketHandler handler,
            CruWebSocketHandler cruHandler,
            TokenService tokenService,
            AmbulanceRepository ambulanceRepository,
            @Value("${cors.allowed-origins:http://localhost:*,http://127.0.0.1:*}") String corsAllowedOrigins) {

        this.handler = handler;
        this.cruHandler = cruHandler;
        this.tokenService = tokenService;
        this.ambulanceRepository = ambulanceRepository;
        this.corsAllowedOrigins = corsAllowedOrigins;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        String[] allowedOriginPatterns = Arrays.stream(corsAllowedOrigins.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toArray(String[]::new);

        // WebSocket das ambulâncias (existente)
        registry
                .addHandler(handler, "/ws/ambulance/{placa}")
                .addInterceptors(
                        new AmbulanceHandshakeInterceptor(
                                tokenService,
                                ambulanceRepository))
                .setAllowedOriginPatterns(allowedOriginPatterns);

        // WebSocket da CRU (Médico Regulador e Rádio Operador)
        registry
                .addHandler(cruHandler, "/ws/cru")
                .addInterceptors(new CruHandshakeInterceptor(tokenService))
                .setAllowedOriginPatterns(allowedOriginPatterns);
    }
}
