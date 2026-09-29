package br.mackenzie.it.smarcities.ambulancemonitor.websocket;

import java.util.Map;

import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;
import org.springframework.web.util.UriTemplate;

import br.mackenzie.it.smarcities.ambulancemonitor.model.Ambulance;
import br.mackenzie.it.smarcities.ambulancemonitor.repository.AmbulanceRepository;
import br.mackenzie.it.smarcities.ambulancemonitor.service.TokenService;

/**
 * Interceptor do handshake WebSocket que realiza:
 * 1. Validação do JWT (enviado via query param ?token=...)
 * 2. Extração da placa da ambulância a partir da URL
 * 3. Verificação se a placa existe no banco de dados
 *
 * Se qualquer etapa falhar, a conexão é rejeitada (retorna false).
 */
public class AmbulanceHandshakeInterceptor
        implements HandshakeInterceptor {

    private final UriTemplate uriTemplate =
            new UriTemplate("/ws/ambulance/{placa}");

    private final TokenService tokenService;
    private final AmbulanceRepository ambulanceRepository;

    public AmbulanceHandshakeInterceptor(
            TokenService tokenService,
            AmbulanceRepository ambulanceRepository) {
        this.tokenService = tokenService;
        this.ambulanceRepository = ambulanceRepository;
    }

    @Override
    public boolean beforeHandshake(
            ServerHttpRequest request,
            ServerHttpResponse response,
            WebSocketHandler wsHandler,
            Map<String, Object> attributes) {

        // ========================================
        // 1. EXTRAIR E VALIDAR O TOKEN JWT
        // ========================================
        // O token é enviado via query param: ws://host/ws/ambulance/{placa}?token=JWT
        String query = request.getURI().getQuery();
        String token = extrairTokenDaQuery(query);

        if (token == null) {
            System.out.println("[WS] Conexão recusada: token ausente");
            response.setStatusCode(HttpStatus.UNAUTHORIZED);
            return false;
        }

        String subject = tokenService.validarToken(token);

        if (subject == null) {
            System.out.println("[WS] Conexão recusada: token inválido ou expirado");
            response.setStatusCode(HttpStatus.UNAUTHORIZED);
            return false;
        }

        // ========================================
        // 2. EXTRAIR A PLACA DA URL
        // ========================================
        Map<String, String> variables =
                uriTemplate.match(request.getURI().getPath());

        String placa = variables.get("placa");

        if (placa == null || placa.isBlank()) {
            System.out.println("[WS] Conexão recusada: placa não informada na URL");
            response.setStatusCode(HttpStatus.BAD_REQUEST);
            return false;
        }

        // ========================================
        // 3. VERIFICAR SE A PLACA EXISTE NO BANCO
        // ========================================
        Ambulance ambulance = ambulanceRepository.findByplaca(placa);

        if (ambulance == null) {
            System.out.println(
                    "[WS] Conexão recusada: placa '" + placa
                            + "' não encontrada no banco");
            response.setStatusCode(HttpStatus.FORBIDDEN);
            return false;
        }

        // ========================================
        // 4. SALVAR DADOS NA SESSÃO WEBSOCKET
        // ========================================
        attributes.put("placa", placa);
        attributes.put("ambulanceId", ambulance.getId());
        attributes.put("subject", subject);

        System.out.println(
                "[WS] Handshake autorizado — placa: " + placa
                        + " | usuário: " + subject);

        return true;
    }

    @Override
    public void afterHandshake(
            ServerHttpRequest request,
            ServerHttpResponse response,
            WebSocketHandler wsHandler,
            Exception exception) {
    }

    // ========================================
    // EXTRAIR TOKEN DA QUERY STRING
    // ========================================
    private String extrairTokenDaQuery(String query) {

        if (query == null || query.isBlank()) {
            return null;
        }

        // Percorre os parâmetros da query (?token=xxx&outro=yyy)
        for (String param : query.split("&")) {
            String[] pair = param.split("=", 2);

            if (pair.length == 2 && "token".equals(pair[0])) {
                return pair[1];
            }
        }

        return null;
    }
}
