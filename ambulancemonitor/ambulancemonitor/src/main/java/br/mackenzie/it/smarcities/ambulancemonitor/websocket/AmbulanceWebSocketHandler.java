package br.mackenzie.it.smarcities.ambulancemonitor.websocket;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

@Component
public class AmbulanceWebSocketHandler extends TextWebSocketHandler {

    // Mapa de sessões: chave = placa da ambulância
    private final Map<String, WebSocketSession> sessions =
            new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {

        String placa =
                (String) session.getAttributes().get("placa");
        String subject =
                (String) session.getAttributes().get("subject");

        sessions.put(placa, session);

        System.out.println(
                "[WS] Ambulância conectada — placa: " + placa
                        + " | usuário: " + subject);
    }

    @Override
    protected void handleTextMessage(
            WebSocketSession session,
            TextMessage message) throws Exception {

        String placa =
                (String) session.getAttributes().get("placa");

        System.out.println(
                "[WS] Mensagem recebida da placa " + placa
                        + ": " + message.getPayload());

        // TODO: processar a mensagem (ex: atualizar localização)
    }

    @Override
    public void afterConnectionClosed(
            WebSocketSession session,
            CloseStatus status) {

        String placa =
                (String) session.getAttributes().get("placa");

        if (placa != null) {
            sessions.remove(placa, session);
        }

        System.out.println(
                "[WS] Ambulância desconectada — placa: " + placa
                        + " | motivo: " + status);
    }

    @Override
    public void handleTransportError(
            WebSocketSession session,
            Throwable exception) {

        String placa =
                (String) session.getAttributes().get("placa");

        System.out.println(
                "[WS] Erro de transporte — placa: " + placa
                        + " | erro: " + exception.getMessage());
    }

    // ========================================
    // ENVIAR MENSAGEM PARA UMA AMBULÂNCIA
    // ========================================
    public void sendToAmbulance(
            String placa,
            String message) {

        WebSocketSession session = sessions.get(placa);

        if (session == null) {
                System.err.println(
                        "[WS ERRO] Nenhuma sessão encontrada para a ambulância " + placa
                );
                return;
        }

        if (!session.isOpen()) {
                System.err.println(
                        "[WS ERRO] Sessão WebSocket fechada para a ambulância " + placa
                );
                return;
        }

        try {
                session.sendMessage(new TextMessage(message));

                System.out.println(
                        "[WS SUCESSO] Mensagem enviada para a ambulância " + placa
                );

        } catch (Exception e) {
                System.err.println(
                        "[WS ERRO] Falha ao enviar mensagem para " + placa
                                + ": " + e.getMessage()
                );
                e.printStackTrace();
        }
        }

    // ========================================
    // VERIFICAR SE UMA AMBULÂNCIA ESTÁ CONECTADA
    // ========================================
    public boolean isConnected(String placa) {
        WebSocketSession session = sessions.get(placa);
        return session != null && session.isOpen();
    }

    // ========================================
    // OBTER TOTAL DE CONEXÕES ATIVAS
    // ========================================
    public int getActiveConnectionsCount() {
        return sessions.size();
    }
}