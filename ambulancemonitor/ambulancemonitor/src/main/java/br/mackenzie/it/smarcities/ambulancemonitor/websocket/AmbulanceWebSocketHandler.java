package br.mackenzie.it.smarcities.ambulancemonitor.websocket;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

@Component
public class AmbulanceWebSocketHandler extends TextWebSocketHandler {

    private final Map<String, WebSocketSession> sessions =
            new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {

        String ambulanceId =
                (String) session.getAttributes().get("ambulanceId");

        sessions.put(ambulanceId, session);

        System.out.println(
                "Ambulância conectada: " + ambulanceId
        );
    }

    @Override
    public void afterConnectionClosed(
            WebSocketSession session,
            org.springframework.web.socket.CloseStatus status) {

        sessions.values().remove(session);

        System.out.println("Ambulância desconectada");
    }

    public void sendToAmbulance(
            String ambulanceId,
            String message) {

        WebSocketSession session = sessions.get(ambulanceId);

        if (session != null && session.isOpen()) {
            try {
                session.sendMessage(new TextMessage(message));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}