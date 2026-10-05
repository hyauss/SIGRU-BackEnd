package br.mackenzie.it.smarcities.ambulancemonitor.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.auth0.jwt.JWT;
import com.auth0.jwt.interfaces.DecodedJWT;

import br.mackenzie.it.smarcities.ambulancemonitor.dto.NovaOcorrenciaTarmDTO;
import br.mackenzie.it.smarcities.ambulancemonitor.dto.OccurrenceDTO;
import br.mackenzie.it.smarcities.ambulancemonitor.model.Occurrence;
import br.mackenzie.it.smarcities.ambulancemonitor.model.RegulacaoMedica;
import br.mackenzie.it.smarcities.ambulancemonitor.model.Despacho;
import br.mackenzie.it.smarcities.ambulancemonitor.model.Enums.StatusOcorrencia;
import br.mackenzie.it.smarcities.ambulancemonitor.service.OccurrenceService;
import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/occurrence")
public class OccurrenceController {
    
    @Autowired
    private OccurrenceService occurrenceService;

    // --- ENDPOINTS WEB (TARM, MÉDICO REGULADOR, RÁDIO OPERADOR) ---

    @PostMapping
    public ResponseEntity<Occurrence> criar(@RequestBody NovaOcorrenciaTarmDTO dto) {
        return ResponseEntity.ok(occurrenceService.criarOcorrenciaTarm(dto));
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
    public ResponseEntity<Occurrence> atualizarRegulacao(
            @PathVariable String id,
            @RequestBody RegulacaoMedica regulacao) {
        return ResponseEntity.ok(occurrenceService.atualizarRegulacaoMedica(id, regulacao));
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
}
