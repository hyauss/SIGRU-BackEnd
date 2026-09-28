package br.mackenzie.it.smarcities.ambulancemonitor.websocket;

import java.util.Map;

import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;
import org.springframework.web.util.UriTemplate;

public class AmbulanceHandshakeInterceptor
        implements HandshakeInterceptor {

    private final UriTemplate uriTemplate =
            new UriTemplate("/ws/ambulance/{ambulanceId}");

    @Override
    public boolean beforeHandshake(
            ServerHttpRequest request,
            ServerHttpResponse response,
            WebSocketHandler wsHandler,
            Map<String, Object> attributes) {

        Map<String, String> variables =
                uriTemplate.match(request.getURI().getPath());

        attributes.put(
                "ambulanceId",
                variables.get("ambulanceId")
        );

        return true;
    }

    @Override
    public void afterHandshake(
            ServerHttpRequest request,
            ServerHttpResponse response,
            WebSocketHandler wsHandler,
            Exception exception) {
    }
}
