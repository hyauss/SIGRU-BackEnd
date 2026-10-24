package br.mackenzie.it.smarcities.ambulancemonitor.websocket;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import com.auth0.jwt.JWT;
import com.auth0.jwt.interfaces.DecodedJWT;

import br.mackenzie.it.smarcities.ambulancemonitor.service.TokenService;

public class CruHandshakeInterceptor implements HandshakeInterceptor {

    private final TokenService tokenService;

    public CruHandshakeInterceptor(TokenService tokenService) {
        this.tokenService = tokenService;
    }

    @Override
    public boolean beforeHandshake(
            ServerHttpRequest request,
            ServerHttpResponse response,
            WebSocketHandler wsHandler,
            Map<String, Object> attributes) {

        String token = extrairTokenDaQuery(request.getURI().getQuery());

        if (token == null) {
            response.setStatusCode(HttpStatus.UNAUTHORIZED);
            return false;
        }

        String subject = tokenService.validarToken(token);

        if (subject == null) {
            response.setStatusCode(HttpStatus.UNAUTHORIZED);
            return false;
        }

        DecodedJWT decoded = JWT.decode(token);

        String usuarioId = decoded.getClaim("id").asString();
        String tipo = decoded.getClaim("tipo").asString();

        if (usuarioId == null || usuarioId.isBlank()
                || tipo == null || tipo.isBlank()) {
            response.setStatusCode(HttpStatus.FORBIDDEN);
            return false;
        }

        if (!tipo.equals("medicalRegulator") && !tipo.equals("radioOperator") && !tipo.equals("assistantTechnician")) {
            response.setStatusCode(HttpStatus.FORBIDDEN);
            return false;
        }

        attributes.put("usuarioId", usuarioId);
        attributes.put("tipo", tipo);
        attributes.put("subject", subject);

        return true;
    }

    @Override
    public void afterHandshake(
            ServerHttpRequest request,
            ServerHttpResponse response,
            WebSocketHandler wsHandler,
            Exception exception) {
    }

    private String extrairTokenDaQuery(String query) {
        if (query == null || query.isBlank()) {
            return null;
        }

        for (String param : query.split("&")) {
            String[] pair = param.split("=", 2);

            if (pair.length == 2 && "token".equals(pair[0])) {
                return pair[1];
            }
        }

        return null;
    }
}