package br.mackenzie.it.smarcities.ambulancemonitor.websocket;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

@Component
public class CruWebSocketHandler extends TextWebSocketHandler {

    // Usuário -> sessões WebSocket abertas
    private final Map<String, Set<WebSocketSession>> sessions =
            new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {

        String usuarioId =
                (String) session.getAttributes().get("usuarioId");

        String tipoUsuario =
                (String) session.getAttributes().get("tipo");

        sessions.computeIfAbsent(
                usuarioId,
                id -> ConcurrentHashMap.newKeySet()
        ).add(session);

        System.out.println(
            "[WS CRU] Usuário conectado: " + usuarioId
            + " | Tipo: " + tipoUsuario
        );
    }

    @Override
    public void afterConnectionClosed(
            WebSocketSession session,
            CloseStatus status) {

        String usuarioId =
                (String) session.getAttributes().get("usuarioId");

        if (usuarioId != null) {
            Set<WebSocketSession> conexoes = sessions.get(usuarioId);

            if (conexoes != null) {
                conexoes.remove(session);

                if (conexoes.isEmpty()) {
                    sessions.remove(usuarioId, conexoes);
                }
            }
        }
    }

    // Enviar notificação para um usuário específico
    public void sendToUser(String usuarioId, String mensagem) {

        Set<WebSocketSession> conexoes = sessions.get(usuarioId);

        if (conexoes == null) {
            return;
        }

        for (WebSocketSession session : conexoes) {
            enviarMensagem(session, mensagem);
        }
    }

    // Enviar notificação para todos os Médicos Reguladores e Rádio Operadores
    public void notificarDesistencia(String mensagem) {

        for (Set<WebSocketSession> conexoes : sessions.values()) {
            for (WebSocketSession session : conexoes) {

                String tipoUsuario =
                        (String) session.getAttributes().get("tipo");

                if ("medicalRegulator".equals(tipoUsuario)
                        || "radioOperator".equals(tipoUsuario)) {

                    enviarMensagem(session, mensagem);
                }
            }
        }
    }

    /**
     * Notifica os Médicos Reguladores quando a equipe da ambulância
     * conclui a triagem de uma ocorrência.
     *
     * @param mensagem JSON com os dados da ocorrência.
     */
    public void notificarTriagemConcluida(String mensagem) {
        for (Set<WebSocketSession> conexoes : sessions.values()) {
            for (WebSocketSession session : conexoes) {
                String tipoUsuario =
                        (String) session.getAttributes().get("tipo");

                if ("medicalRegulator".equals(tipoUsuario)) {
                    enviarMensagem(session, mensagem);
                }
            }
        }
    }

    /**
     * Notifica a CRU quando uma ambulância relata risco
     * durante o atendimento de uma ocorrência.
     *
     * @param mensagem JSON contendo os dados do risco relatado.
     */
    public void notificarRiscoRelatado(String mensagem) {

        for (Set<WebSocketSession> conexoes : sessions.values()) {
            for (WebSocketSession session : conexoes) {

                String tipoUsuario =
                        (String) session.getAttributes().get("tipo");

                if ("medicalRegulator".equals(tipoUsuario)
                        || "radioOperator".equals(tipoUsuario)) {

                    enviarMensagem(session, mensagem);
                }
            }
        }
    }

    /**
     * Notifica os Rádio Operadores quando uma ambulância
     * está aguardando liberação após concluir o atendimento.
     *
     * @param mensagem JSON com os dados da ocorrência.
     */
    public void notificarAguardandoLiberacaoRo(String mensagem) {
        for (Set<WebSocketSession> conexoes : sessions.values()) {
            for (WebSocketSession session : conexoes) {
                String tipoUsuario =
                        (String) session.getAttributes().get("tipo");

                if ("radioOperator".equals(tipoUsuario)) {
                    enviarMensagem(session, mensagem);
                }
            }
        }
    }

    /**
     * Notifica os Médicos Reguladores quando uma ocorrência
     * está aguardando finalização após a liberação pelo RO.
     *
     * @param mensagem JSON com os dados da ocorrência.
     */
    public void notificarAguardandoFinalizacaoMr(String mensagem) {
        for (Set<WebSocketSession> conexoes : sessions.values()) {
            for (WebSocketSession session : conexoes) {
                String tipoUsuario =
                        (String) session.getAttributes().get("tipo");

                if ("medicalRegulator".equals(tipoUsuario)) {
                    enviarMensagem(session, mensagem);
                }
            }
        }
    }

    /**
     * Notifica os Rádio-Operadores para atualizarem
     * os dados do painel principal.
     *
     * @param mensagem JSON contendo o evento de atualização.
     */
    public void notificarAtualizacaoPainelRo(String mensagem) {

        System.out.println(
            "[WS CRU] Iniciando envio. Usuários conectados: "
            + sessions.size()
        );

        int enviados = 0;

        for (Set<WebSocketSession> conexoes : sessions.values()) {
            for (WebSocketSession session : conexoes) {

                String tipoUsuario =
                    (String) session.getAttributes().get("tipo");

                System.out.println(
                    "[WS CRU] Sessão: " + session.getId()
                    + " | Tipo: " + tipoUsuario
                    + " | Aberta: " + session.isOpen()
                );

                if ("radioOperator".equals(tipoUsuario)) {
                    enviarMensagem(session, mensagem);
                    enviados++;
                }
            }
        }

        System.out.println(
            "[WS CRU] Sessões RO selecionadas para envio: " + enviados
        );
    }

    /**
     * Notifica TARM, Médicos Reguladores e Rádio Operadores
     * quando a vítima abandona a cena da ocorrência.
     *
     * @param mensagem JSON com os dados do abandono.
     */
    public void notificarAbandonoCena(String mensagem) {

        for (Set<WebSocketSession> conexoes : sessions.values()) {
            for (WebSocketSession session : conexoes) {

                String tipoUsuario =
                    (String) session.getAttributes().get("tipo");

                if ("medicalRegulator".equals(tipoUsuario)
                        || "radioOperator".equals(tipoUsuario)
                        || "assistantTechnician".equals(tipoUsuario)) {

                    enviarMensagem(session, mensagem);
                }
            }
        }
    }

    /**
     * Notifica os Médicos Reguladores para atualizarem
     * a lista de emergências após a criação de uma ocorrência.
     *
     * @param mensagem JSON contendo o evento de atualização.
     */
    public void notificarAtualizacaoEmergenciasMr(String mensagem) {

        for (Set<WebSocketSession> conexoes : sessions.values()) {
            for (WebSocketSession session : conexoes) {

                String tipoUsuario =
                        (String) session.getAttributes().get("tipo");

                if ("medicalRegulator".equals(tipoUsuario)) {
                    enviarMensagem(session, mensagem);
                }
            }
        }
    }

    /**
     * Notifica TARM e Rádio Operadores quando o Médico
     * Regulador finaliza uma emergência.
     *
     * @param mensagem JSON com os dados da ocorrência finalizada.
     */
    public void notificarEmergenciaFinalizada(String mensagem) {

        for (Set<WebSocketSession> conexoes : sessions.values()) {
            for (WebSocketSession session : conexoes) {

                String tipoUsuario =
                        (String) session.getAttributes().get("tipo");

                if ("assistantTechnician".equals(tipoUsuario)
                        || "radioOperator".equals(tipoUsuario)) {

                    enviarMensagem(session, mensagem);
                }
            }
        }
    }

    /**
     * Notifica os Técnicos Auxiliares de Regulação Médica (TARM)
     * quando o status de uma ocorrência ativa é atualizado.
     *
     * @param mensagem JSON com os dados da ocorrência.
     */
    public void notificarAtualizacaoEmergenciasTarm(String mensagem) {

        for (Set<WebSocketSession> conexoes : sessions.values()) {
            for (WebSocketSession session : conexoes) {

                String tipoUsuario =
                        (String) session.getAttributes().get("tipo");

                if ("assistantTechnician".equals(tipoUsuario)) {
                    enviarMensagem(session, mensagem);
                }
            }
        }
    }

    private void enviarMensagem(
            WebSocketSession session,
            String mensagem) {

        if (session.isOpen()) {
            try {
                synchronized (session) {
                    session.sendMessage(new TextMessage(mensagem));
                }
            } catch (Exception e) {
                System.out.println(
                        "[WS CRU] Erro ao enviar mensagem: "
                                + e.getMessage());
            }
        }
    }
}