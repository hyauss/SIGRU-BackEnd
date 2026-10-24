package br.mackenzie.it.smarcities.ambulancemonitor.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.auth0.jwt.JWT;
import com.auth0.jwt.interfaces.DecodedJWT;

import br.mackenzie.it.smarcities.ambulancemonitor.dto.NovaOcorrenciaTarmDTO;
import br.mackenzie.it.smarcities.ambulancemonitor.dto.OccurrenceDTO;
import br.mackenzie.it.smarcities.ambulancemonitor.model.Despacho;
import br.mackenzie.it.smarcities.ambulancemonitor.model.Occurrence;
import br.mackenzie.it.smarcities.ambulancemonitor.model.RegulacaoMedica;
import br.mackenzie.it.smarcities.ambulancemonitor.model.Enums.StatusOcorrencia;
import br.mackenzie.it.smarcities.ambulancemonitor.service.OccurrenceService;
import br.mackenzie.it.smarcities.ambulancemonitor.service.TokenService;
import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/occurrence")
public class OccurrenceController {
    
    @Autowired
    private OccurrenceService occurrenceService;

    @Autowired
    private TokenService tokenService;

    // --- ENDPOINTS WEB (TARM, MÉDICO REGULADOR, RÁDIO OPERADOR) ---

    @PostMapping
    public ResponseEntity<Occurrence> criar(@RequestBody NovaOcorrenciaTarmDTO dto, HttpServletRequest request) {
        String usuarioId = obterUsuarioIdAutenticado(request);
        return ResponseEntity.ok(occurrenceService.criarOcorrenciaTarm(dto, usuarioId) );
    }

    @GetMapping
    public ResponseEntity<List<Occurrence>> listar(@RequestParam(required = false) StatusOcorrencia status) {
        return ResponseEntity.ok(occurrenceService.listar(status));
    }

    @GetMapping("/ativas")
    public ResponseEntity<List<Occurrence>> listarAtivas() {
        return ResponseEntity.ok(occurrenceService.listarAtivas());
    }

    @GetMapping("/historico")
    public ResponseEntity<List<Occurrence>> listarHistorico() {
        return ResponseEntity.ok(occurrenceService.listarHistorico());
    }

    @GetMapping("/medico-regulador")
    public ResponseEntity<List<Occurrence>> listarParaRegulacaoMedica() {
        return ResponseEntity.ok(occurrenceService.listarParaRegulacaoMedica());
    }

    @GetMapping("/search")
    public ResponseEntity<List<Occurrence>> buscar(
            @RequestParam(required = false, defaultValue = "telefone") String tipo,
            @RequestParam(required = false, defaultValue = "") String query) {
        return ResponseEntity.ok(occurrenceService.buscar(tipo, query));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Occurrence> buscarPorId(@PathVariable String id) {
        return ResponseEntity.ok(occurrenceService.buscarPorId(id));
    }

    @PutMapping("/{id}/regulacao")
    public ResponseEntity<Occurrence> atualizarRegulacao(@PathVariable String id, @RequestBody RegulacaoMedica regulacao, HttpServletRequest request) {

        String medicoId = obterUsuarioIdAutenticado(request);

        return ResponseEntity.ok(
            occurrenceService.atualizarRegulacaoMedica(id, regulacao, medicoId)
        );
    }

    @PutMapping("/conduta/{id}")
    public ResponseEntity<Occurrence> atualizarConduta(
            @PathVariable String id,
            @RequestBody OccurrenceDTO conduta) {
        return ResponseEntity.ok(occurrenceService.atualizarConduta(id, conduta));
    }

    @PutMapping("/{id}/despacho")
    public ResponseEntity<Occurrence> despachar(
            @PathVariable String id,
            @RequestBody Despacho despacho) {
        return ResponseEntity.ok(occurrenceService.despachar(id, despacho));
    }

    // --- ENDPOINTS MOBILE (AMBULÂNCIA / SOCORRISTA) ---

    @GetMapping("/byPlaca/{placa}")
    public ResponseEntity<Occurrence> getByPlaca(@PathVariable String placa) {
        return ResponseEntity.ok(occurrenceService.getByPlaca(placa));
    }

    
    /**
     * Retorna as emergências de cobrança vinculadas a uma ocorrência.
     *
     * @param id ID da ocorrência original.
     * @return Lista de emergências de cobrança.
     */
    @GetMapping("/{id}/cobrancas")
    public ResponseEntity<List<Occurrence>> listarCobrancas(
            @PathVariable String id) {

        return ResponseEntity.ok(
                occurrenceService.listarCobrancas(id)
        );
    }

    @GetMapping("/{id}/desistencia")
    public ResponseEntity<Occurrence> buscarDesistencia(@PathVariable String id) {
        Occurrence desistencia = occurrenceService.buscarDesistencia(id);

        return desistencia != null
            ? ResponseEntity.ok(desistencia)
            : ResponseEntity.notFound().build();
    }

    @PatchMapping("/patch")
    public ResponseEntity<Occurrence> patch(
            HttpServletRequest request,
            @RequestBody OccurrenceDTO dto) {

        String token = request.getHeader("Authorization").substring(7);
        DecodedJWT decoded = JWT.decode(token);
        String placa = decoded.getClaim("ambulancePlate").asString();

        return ResponseEntity.ok(
            occurrenceService.patch(placa, dto)
        );
    }

    /**
     * Registra a finalização da passagem do caso no hospital.
     *
     * @param request Requisição autenticada da ambulância.
     * @return Ocorrência atualizada.
     */
    @PatchMapping("/passagem-caso")
    public ResponseEntity<Occurrence> finalizarPassagemCaso(
            HttpServletRequest request) {

        String authorization = request.getHeader("Authorization");

        if (authorization == null || !authorization.startsWith("Bearer ")) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Token não informado"
            );
        }

        var decoded = tokenService.validarEObterToken(
            authorization.substring(7)
        );

        if (decoded == null) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Token inválido ou expirado"
            );
        }

        String placa = decoded.getClaim("ambulancePlate").asString();

        if (placa == null || placa.isBlank()) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Ambulância não identificada"
            );
        }

        return ResponseEntity.ok(
            occurrenceService.finalizarPassagemCaso(placa)
        );
    }

    /**
     * Finaliza uma ocorrência com risco relatado após o registro
     * do acionamento de outro órgão pelo Médico Regulador.
     *
     * @param id ID da ocorrência.
     * @param dados Órgão acionado e retorno recebido.
     * @param request Requisição autenticada.
     * @return Ocorrência atualizada.
     */
    @PatchMapping("/{id}/risco-relatado/finalizar")
    public ResponseEntity<Occurrence> finalizarRiscoRelatado(
            @PathVariable String id,
            @RequestBody Map<String, String> dados,
            HttpServletRequest request) {

        obterUsuarioIdAutenticado(request);

        return ResponseEntity.ok(
            occurrenceService.finalizarRiscoRelatado(
                id,
                dados.get("orgaoAcionado"),
                dados.get("retornoOrgao")
            )
        );
    }

    @PostMapping("/reservar-id")
    public ResponseEntity<Map<String, String>> reservarId(HttpServletRequest request) {
        String usuarioId = obterUsuarioIdAutenticado(request);

        return ResponseEntity.ok(occurrenceService.reservarId(usuarioId));
    }

    private String obterUsuarioIdAutenticado(HttpServletRequest request) {
        String authorization = request.getHeader("Authorization");

        if (authorization == null || !authorization.startsWith("Bearer ")) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Token não informado"
            );
        }

        String token = authorization.substring(7);

        var decoded = tokenService.validarEObterToken(token);

        if (decoded == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Token inválido ou expirado"
            );
        }

        String usuarioId = decoded.getClaim("id").asString();

        if (usuarioId == null || usuarioId.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Usuário não identificado"
            );
        }

        return usuarioId;
    }

    @PutMapping("/{id}/cancelamento-mr")
    public ResponseEntity<Occurrence> cancelarPeloMr(
            @PathVariable String id,
            @RequestBody Map<String, String> dados,
            HttpServletRequest request) {

        String medicoId = obterUsuarioIdAutenticado(request);

        return ResponseEntity.ok(
                occurrenceService.cancelarPeloMr(
                        id,
                        dados.get("gravidade"),
                        dados.get("motivo"),
                        dados.get("descricao"),
                        medicoId
                )
        );
    }

    @DeleteMapping("/reservar-id/{id}")
    public ResponseEntity<Void> descartarId(
            @PathVariable String id,
            HttpServletRequest request
    ) {
        String usuarioId = obterUsuarioIdAutenticado(request);

        occurrenceService.descartarId(id, usuarioId);

        return ResponseEntity.noContent().build();
    }

    /**
     * Confirma a liberação da ambulância pelo Rádio Operador.
     */
    @PatchMapping("/{id}/liberar-ambulancia")
    public ResponseEntity<Occurrence> liberarAmbulanciaPeloRo(
            @PathVariable String id,
            HttpServletRequest request) {

        obterUsuarioIdAutenticado(request);

        return ResponseEntity.ok(
            occurrenceService.liberarAmbulanciaPeloRo(id)
        );
    }

    /**
     * Finaliza a ocorrência pelo Médico Regulador,
     * independentemente do status da ambulância.
     */
    @PatchMapping("/{id}/finalizar-atendimento")
    public ResponseEntity<Occurrence> finalizarAtendimentoPeloMr(
            @PathVariable String id,
            HttpServletRequest request) {

        obterUsuarioIdAutenticado(request);

        return ResponseEntity.ok(
            occurrenceService.finalizarAtendimentoPeloMr(id)
        );
    }

    /**
     * Registra o abandono de cena pela vítima durante o atendimento.
     *
     * Encerra a ocorrência, disponibiliza a ambulância
     * e notifica TARM, Médico Regulador e Rádio Operador.
     *
     * @param id ID da ocorrência.
     * @param request Requisição autenticada.
     * @return Ocorrência atualizada.
     */
    @PatchMapping("/{id}/abandonar-cena")
    public ResponseEntity<Occurrence> abandonarCena(
            @PathVariable String id,
            @RequestBody Map<String, String> body) {

        String descricao = body.get("descricao");

        Occurrence occurrence = occurrenceService.abandonarCena(
            id,
            descricao
        );

        return ResponseEntity.ok(occurrence);
    }
}
