package br.mackenzie.it.smarcities.ambulancemonitor.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.regex.Pattern;
import java.util.UUID;

import org.apache.catalina.manager.StatusManagerServlet;
import org.bson.types.ObjectId;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.fasterxml.jackson.databind.ObjectMapper;

import br.mackenzie.it.smarcities.ambulancemonitor.dto.NovaOcorrenciaTarmDTO;
import br.mackenzie.it.smarcities.ambulancemonitor.dto.OccurrenceDTO;
import br.mackenzie.it.smarcities.ambulancemonitor.model.Ambulance;
import br.mackenzie.it.smarcities.ambulancemonitor.model.AtendimentoMovel;
import br.mackenzie.it.smarcities.ambulancemonitor.model.AtualizacaoOcorrencia;
import br.mackenzie.it.smarcities.ambulancemonitor.model.CampoAtualizado;
import br.mackenzie.it.smarcities.ambulancemonitor.model.Cancelamento;
import br.mackenzie.it.smarcities.ambulancemonitor.model.Despacho;
import br.mackenzie.it.smarcities.ambulancemonitor.model.Occurrence;
import br.mackenzie.it.smarcities.ambulancemonitor.model.RegulacaoMedica;
import br.mackenzie.it.smarcities.ambulancemonitor.model.RiscoRelatado;
import br.mackenzie.it.smarcities.ambulancemonitor.model.TriagemTarm;
import br.mackenzie.it.smarcities.ambulancemonitor.model.Enums.AmbulanceStatus;
import br.mackenzie.it.smarcities.ambulancemonitor.model.Enums.StatusOcorrencia;
import br.mackenzie.it.smarcities.ambulancemonitor.repository.AmbulanceRepository;
import br.mackenzie.it.smarcities.ambulancemonitor.repository.OccurrenceRepository;
import br.mackenzie.it.smarcities.ambulancemonitor.websocket.AmbulanceWebSocketHandler;
import br.mackenzie.it.smarcities.ambulancemonitor.websocket.CruWebSocketHandler;
import br.mackenzie.it.smarcities.ambulancemonitor.model.Hospital;
import br.mackenzie.it.smarcities.ambulancemonitor.repository.HospitalRepository;

@Service
public class OccurrenceService {

    private final OccurrenceRepository occurrenceRepository;
    private final AmbulanceRepository ambulanceRepository;
    private final CruWebSocketHandler cruWebSocketHandler;
    private final AmbulanceWebSocketHandler ambulanceWebSocketHandler;
    private final ObjectMapper objectMapper;
    private final ConcurrentMap<String, String> idsReservados = new ConcurrentHashMap<>();
    private final HospitalRepository hospitalRepository;
    private final Object bloqueioRegistro = new Object();

    public OccurrenceService(OccurrenceRepository occurrenceRepository,
                             AmbulanceRepository ambulanceRepository,
                             HospitalRepository hospitalRepository,
                             CruWebSocketHandler cruWebSocketHandler,
                             AmbulanceWebSocketHandler ambulanceWebSocketHandler,
                             ObjectMapper objectMapper) {
        this.occurrenceRepository = occurrenceRepository;
        this.ambulanceRepository = ambulanceRepository;
        this.hospitalRepository = hospitalRepository;
        this.cruWebSocketHandler = cruWebSocketHandler;
        this.ambulanceWebSocketHandler = ambulanceWebSocketHandler;
        this.objectMapper = objectMapper;
    }

    /**
     * Cria uma nova ocorrência vinda da interface Web do TARM.
     */
    public Occurrence criarOcorrenciaTarm(NovaOcorrenciaTarmDTO dto, String usuarioId) {
        synchronized (bloqueioRegistro) {
            return criarOcorrenciaTarmInterno(dto, usuarioId);
        }
    }

    private Occurrence criarOcorrenciaTarmInterno(NovaOcorrenciaTarmDTO dto, String usuarioId) {
        Occurrence occurrence = new Occurrence();
        String id = dto.getId();

        if (id == null || id.isBlank()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "O ID da ocorrência é obrigatório"
            );
        }

        if (!usuarioId.equals(idsReservados.get(id))) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "ID não reservado ou não pertence ao usuário"
            );
        }

        if (occurrenceRepository.existsById(id)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Já existe uma ocorrência com esse ID"
            );
        }

        occurrence.setId(id);
        TriagemTarm triagem = dto.getTriagemTarm();
        if (triagem != null) {
            triagem.setTarmId(usuarioId);
        }
        occurrence.setTriagemTarm(triagem);
        occurrence.setDataHoraAbertura(LocalDateTime.now());
        occurrence.setOccurrenceType("NEW");
        occurrence.setTipoLigacao(dto.getTipoLigacao());
        occurrence.setSolicitante(dto.getSolicitante());
        occurrence.setLocalizacao(dto.getLocalizacao());
        occurrence.setTriagemTarm(dto.getTriagemTarm());
        occurrence.setCancelamento(dto.getCancelamento());

        String tipo = dto.getTipoLigacao() != null ? dto.getTipoLigacao().toUpperCase() : "";

        if (dto.getCancelamento() != null) {
            // Se for cancelamento, seta o status como cancelada
            occurrence.setStatus(StatusOcorrencia.CANCELADA);
            occurrence.setDataHoraFechamento(LocalDateTime.now());
        } else if (tipo.contains("COBRANÇA") || tipo.contains("COBRANCA")) {
            // Se for cobrança seta o status para finalizada
            occurrence.setStatus(StatusOcorrencia.FINALIZADA);

            // Recupera emergência que está sendo cobrada
            String idAssociado = dto.getOcorrenciaAssociadaId();

            if (idAssociado == null || idAssociado.isBlank()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Uma cobrança precisa estar associada a uma ocorrência"
                );
            }

            Occurrence original = buscarPorId(idAssociado);

            if (original.getStatus() == StatusOcorrencia.FINALIZADA || original.getStatus() == StatusOcorrencia.CANCELADA || original.getStatus() == StatusOcorrencia.ATENDIMENTO_REALIZADO || original.getStatus() == StatusOcorrencia.DESISTENCIA || original.getStatus() == StatusOcorrencia.ATENDIDO_POR_OUTRO_ORGAO) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Não é possível registrar cobrança para uma ocorrência encerrada"
                );
            }

            occurrence.setOcorrenciaAssociadaId(original.getId());

            AtualizacaoOcorrencia atualizacao = criarAtualizacaoCobranca(dto.getTriagemTarm());

            if (atualizacao != null) {
                if (original.getAtualizacoes() == null) {
                    original.setAtualizacoes(new ArrayList<>());
                }
                original.getAtualizacoes().add(atualizacao);
            }

            original.setHasCobranca(true);

            occurrenceRepository.save(original);
        
        } else if (tipo.contains("DESISTÊNCIA") || tipo.contains("DESISTENCIA")) {

            occurrence.setStatus(StatusOcorrencia.FINALIZADA);
            occurrence.setDataHoraFechamento(LocalDateTime.now());

            String motivo = dto.getMotivoDesistencia();

            if (motivo == null || motivo.isBlank()) {
                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "O motivo da desistência é obrigatório"
                );
            }

            occurrence.setMotivoDesistencia(motivo.trim());

            String idAssociado = dto.getOcorrenciaAssociadaId();

            if (idAssociado == null || idAssociado.isBlank()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Uma desistência precisa estar associada a uma ocorrência"
                );
            }

            Occurrence original = buscarPorId(idAssociado);

            if (original.getStatus() == StatusOcorrencia.FINALIZADA || original.getStatus() == StatusOcorrencia.CANCELADA || original.getStatus() == StatusOcorrencia.DESISTENCIA || original.getStatus() == StatusOcorrencia.ATENDIMENTO_REALIZADO) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Não é possível registrar desistência para uma ocorrência encerrada"
                );
            }

            occurrence.setMotivoDesistencia(dto.getMotivoDesistencia().trim());

            occurrence.setOcorrenciaAssociadaId(original.getId());
            
            original.setMotivoDesistencia(motivo.trim());

            original.setStatus(StatusOcorrencia.DESISTENCIA);
            original.setDataHoraFechamento(LocalDateTime.now());

            occurrenceRepository.save(original);

        } else if (tipo.contains("TROTE") || tipo.contains("ENGANO") || tipo.contains("INFORMAÇÕES") || tipo.contains("ORIENTAÇÃO")) {
            occurrence.setStatus(StatusOcorrencia.FINALIZADA);
        } else if (tipo.contains("ATENDIMENTO") || tipo.contains("AMV")) {
            occurrence.setStatus(StatusOcorrencia.EM_REGULACAO);
        } else {
            occurrence.setStatus(StatusOcorrencia.ABERTA);
        }

        Occurrence salva = occurrenceRepository.save(occurrence);

        idsReservados.remove(id, usuarioId);

        // Atualiza as listas do MR e do RO quando uma cobrança é registrada.
        if (tipo.contains("COBRANÇA") || tipo.contains("COBRANCA")) {
            try {
                String ocorrenciaOriginalId = salva.getOcorrenciaAssociadaId();

                // Notifica o Médico Regulador.
                Map<String, Object> mensagemMr = new LinkedHashMap<>();
                mensagemMr.put("tipo", "ATUALIZAR_EMERGENCIAS_MR");
                mensagemMr.put("ocorrenciaId", ocorrenciaOriginalId);
                mensagemMr.put("hasCobranca", true);

                cruWebSocketHandler.notificarAtualizacaoEmergenciasMr(
                    objectMapper.writeValueAsString(mensagemMr)
                );

                // Notifica o Rádio Operador.
                Map<String, Object> mensagemRo = new LinkedHashMap<>();
                mensagemRo.put("tipo", "ATUALIZAR_PAINEL_RO");
                mensagemRo.put("ocorrenciaId", ocorrenciaOriginalId);
                mensagemRo.put("hasCobranca", true);

                cruWebSocketHandler.notificarAtualizacaoPainelRo(
                    objectMapper.writeValueAsString(mensagemRo)
                );

                System.out.println(
                    "[WS CRU] Cobrança registrada. Atualização enviada ao MR e RO: "
                        + ocorrenciaOriginalId
                );

            } catch (Exception e) {
                System.err.println(
                    "[WS CRU] Erro ao notificar cobrança ao MR e RO: "
                        + e.getMessage()
                );
            }
        }

        if (tipo.contains("DESISTÊNCIA") || tipo.contains("DESISTENCIA")) {
            Occurrence original = buscarPorId(salva.getOcorrenciaAssociadaId());
            notificarDesistencia(original, salva.getMotivoDesistencia());
        }

        // Atualiza a tabela do MR quando uma nova emergência
        // é criada e encaminhada para regulação médica.
        if (salva.getStatus() == StatusOcorrencia.EM_REGULACAO) {
            try {
                Map<String, Object> mensagem = new LinkedHashMap<>();
                mensagem.put("tipo", "ATUALIZAR_EMERGENCIAS_MR");
                mensagem.put("ocorrenciaId", salva.getId());

                cruWebSocketHandler.notificarAtualizacaoEmergenciasMr(
                    objectMapper.writeValueAsString(mensagem)
                );

                System.out.println(
                    "[WS CRU] Nova emergência enviada para atualização do MR: "
                        + salva.getId()
                );
            } catch (Exception e) {
                System.err.println(
                    "[WS CRU] Erro ao notificar nova emergência ao MR: "
                        + e.getMessage()
                );
            }
        }

        return salva;
    }

    /**
     * Lista ocorrências (opcionalmente filtrando por status).
     */
    public List<Occurrence> listar(StatusOcorrencia status) {
        if (status != null) {
            return occurrenceRepository.findByStatus(status);
        }
        return occurrenceRepository.findAllByOrderByDataHoraAberturaDesc();
    }

    /**
     * Lista todas as ocorrências ativas (não encerradas).
     */
    public List<Occurrence> listarAtivas() {
        List<StatusOcorrencia> encerradas = List.of(StatusOcorrencia.FINALIZADA, StatusOcorrencia.CANCELADA, StatusOcorrencia.DESISTENCIA, StatusOcorrencia.ATENDIMENTO_REALIZADO, StatusOcorrencia.MR_ORIENTOU, StatusOcorrencia.ATENDIDO_POR_OUTRO_ORGAO, StatusOcorrencia.ABANDONO_CENA);
        return occurrenceRepository.findByStatusNotInOrderByDataHoraAberturaDesc(encerradas);
    }

    /**
     * Lista histórico de ocorrências encerradas (Finalizadas ou Canceladas).
     */
    public List<Occurrence> listarHistorico() {
        List<StatusOcorrencia> encerradas = List.of(StatusOcorrencia.FINALIZADA, StatusOcorrencia.CANCELADA, StatusOcorrencia.DESISTENCIA, StatusOcorrencia.ATENDIMENTO_REALIZADO, StatusOcorrencia.MR_ORIENTOU, StatusOcorrencia.ATENDIDO_POR_OUTRO_ORGAO, StatusOcorrencia.ABANDONO_CENA);
        return occurrenceRepository.findByStatusInOrderByDataHoraFechamentoDesc(encerradas);
    }

    /**
     * Lista ocorrências relevantes para o Médico Regulador.
     */
    public List<Occurrence> listarParaRegulacaoMedica() {
        List<StatusOcorrencia> regulacao = List.of(
            StatusOcorrencia.EM_REGULACAO,
            StatusOcorrencia.AGUARDANDO_DESPACHO,
            StatusOcorrencia.EM_ATENDIMENTO,
            StatusOcorrencia.RISCO_RELATADO,
            StatusOcorrencia.AGUARDANDO_FINALIZACAO
        );

        return occurrenceRepository
            .findByStatusInOrderByDataHoraAberturaDesc(regulacao);
    }

    /**
     * Busca ocorrências por tipo (telefone, nome, logradouro) para consultas no TARM.
     */
    public List<Occurrence> buscar(String tipo, String query) {
        if (query == null || query.isBlank()) {
            return listarAtivas();
        }
        String cleanQuery = query.trim();
        if ("telefone".equalsIgnoreCase(tipo)) {
            String digits = cleanQuery.replaceAll("[^0-9]", "");
            if (!digits.isEmpty()) {
                // Intercala os dígitos com \D* para aceitar qualquer caractere de máscara (parênteses, espaços, traços)
                // Exemplo: "11987654321" ou "(11) 98765-4321" geram "1\D*1\D*9\D*8..."
                // que casa tanto com dados formatados quanto sem formatação no MongoDB
                String regex = String.join("\\D*", digits.split(""));
                return occurrenceRepository.findByTelefone(regex);
            }
            return occurrenceRepository.findByTelefone(Pattern.quote(cleanQuery));
        } else if ("nome".equalsIgnoreCase(tipo)) {
            return occurrenceRepository.findByNomeSolicitante(cleanQuery);
        } else if ("logradouro".equalsIgnoreCase(tipo)) {
            return occurrenceRepository.findByLogradouro(cleanQuery);
        }
        return occurrenceRepository.findAllByOrderByDataHoraAberturaDesc();
    }

    /**
     * Busca ocorrência pelo ID (ou número de emergência).
     */
    public Occurrence buscarPorId(String id) {
        return occurrenceRepository.findById(id)
                .or(() -> occurrenceRepository.findAll().stream()
                        .filter(o -> id.equals(o.getNumeroEmergencia()) || id.equals(o.getId()))
                        .findFirst())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ocorrência não encontrada"));
    }

    /**
     * Atualiza a regulação médica de uma ocorrência.
     *
     * Registra automaticamente o identificador da regulação,
     * o médico responsável e o horário de início.
     *
     * @param id ID da ocorrência.
     * @param dados Dados da regulação enviados pelo frontend.
     * @param medicoId ID do médico autenticado.
     * @return Ocorrência atualizada.
     */
    public Occurrence atualizarRegulacaoMedica(
            String id,
            RegulacaoMedica dados,
            String medicoId) {

        Occurrence occurrence = buscarPorId(id);

        if (dados == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Os dados da regulação são obrigatórios"
            );
        }

        RegulacaoMedica regulacao = occurrence.getRegulacaoMedica();

        if (regulacao == null) {
            regulacao = new RegulacaoMedica();
        }

        if (regulacao.getId() == null || regulacao.getId().isBlank()) {
            regulacao.setId(UUID.randomUUID().toString());
        }

        if (regulacao.getMedicoId() == null || regulacao.getMedicoId().isBlank()) {
            regulacao.setMedicoId(medicoId);
        }

        if (regulacao.getInicio() == null) {
            regulacao.setInicio(LocalDateTime.now());
        }

        regulacao.setClassificacaoRisco(dados.getClassificacaoRisco());
        regulacao.setPrecisaAmbulancia(dados.isPrecisaAmbulancia());
        regulacao.setTipoAmbulancia(dados.getTipoAmbulancia());

        occurrence.setRegulacaoMedica(regulacao);

        if (regulacao.isPrecisaAmbulancia()) {
            occurrence.setStatus(StatusOcorrencia.AGUARDANDO_DESPACHO);
        } else {
            occurrence.setStatus(StatusOcorrencia.FINALIZADA);
        }

        Occurrence salva = occurrenceRepository.save(occurrence);

        // Quando o MR solicita ambulância, atualiza o painel do RO.
        if (salva.getStatus() == StatusOcorrencia.AGUARDANDO_DESPACHO) {
            try {
                Map<String, Object> mensagem = new LinkedHashMap<>();
                mensagem.put("tipo", "ATUALIZAR_PAINEL_RO");
                mensagem.put("ocorrenciaId", salva.getId());

                cruWebSocketHandler.notificarAtualizacaoPainelRo(
                    objectMapper.writeValueAsString(mensagem)
                );

                System.out.println(
                    "[WS CRU] Emergência regulada enviada ao painel RO: "
                        + salva.getId()
                );
            } catch (Exception e) {
                System.err.println(
                    "[WS CRU] Erro ao atualizar painel RO: "
                        + e.getMessage()
                );
            }
        }

        // Atualiza a lista de emergências ativas do TARM após a regulação médica.
        try {
            Map<String, Object> mensagem = new LinkedHashMap<>();

            mensagem.put("tipo", "ATUALIZAR_EMERGENCIAS_TARM");
            mensagem.put("ocorrenciaId", salva.getId());
            mensagem.put("status", salva.getStatus().name());

            cruWebSocketHandler.notificarAtualizacaoEmergenciasTarm(
                objectMapper.writeValueAsString(mensagem)
            );

            System.out.println(
                "[WS CRU] Regulação médica concluída. Atualização enviada ao TARM: "
                    + salva.getId()
            );

        } catch (Exception e) {
            System.err.println(
                "[WS CRU] Erro ao atualizar TARM após regulação: "
                    + e.getMessage()
            );
        }

        return salva;
    }

    public Occurrence atualizarConduta(String id, OccurrenceDTO dto) {
        Occurrence occurrence = buscarPorId(id);

        if (!occurrence.isTriageCompleted()) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "A conduta só pode ser definida após a conclusão da triagem"
            );
        }

        // Impede definir uma segunda conduta.
        if (occurrence.getConclusionType() != null && !occurrence.getConclusionType().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A conduta desta ocorrência já foi definida"
            );
        }

        if (dto == null || dto.conclusionType() == null || dto.conclusionType().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A conduta é obrigatória"
            );
        }

        String conduta = dto.conclusionType().trim();

        boolean transporteImediato = conduta.equals("Transporte imediato - Vaga normal") ||
                conduta.equals("Transporte imediato - Vaga zero");

        boolean tratamentoLocal = conduta.equals("Tratamento no local");

        List<Map<String, Object>> vitimas = occurrence.getVictims();

        if (vitimas == null || vitimas.isEmpty()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "A ocorrência não possui pacientes cadastrados"
            );
        }

        List<String> idsSelecionados = new ArrayList<>(
            dto.pacientesParaTransporte() != null
                ? dto.pacientesParaTransporte()
                : List.of()
        );

        if (transporteImediato && vitimas.size() == 1) {
            Object idUnicaVitima = vitimas.get(0).get("id");

            if (idUnicaVitima != null) {
                idsSelecionados = List.of(idUnicaVitima.toString());
            }
        }

        if (transporteImediato && idsSelecionados.isEmpty()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Selecione pelo menos um paciente para transporte"
            );
        }

        List<String> idsValidos = vitimas.stream()
                .map(paciente -> paciente.get("id"))
                .filter(java.util.Objects::nonNull)
                .map(Object::toString)
                .toList();

        if (idsSelecionados.stream().distinct().count() != idsSelecionados.size()
                || !idsValidos.containsAll(idsSelecionados)) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "A seleção contém pacientes inválidos ou duplicados"
            );
        }

        List<Map<String, Object>> vitimasAtualizadas = new ArrayList<>();

        for (int i = 0; i < vitimas.size(); i++) {
            Map<String, Object> pacienteAtualizado =
                    new LinkedHashMap<>(vitimas.get(i));

            String pacienteId = pacienteAtualizado.get("id") != null
                    ? pacienteAtualizado.get("id").toString()
                    : null;

            String nome = pacienteAtualizado.get("name") != null
                    ? pacienteAtualizado.get("name").toString().trim()
                    : "";

            if (nome.isBlank()) {
                pacienteAtualizado.put("name", "Paciente " + (i + 1));
            }

            boolean precisaHospital = transporteImediato
                    && idsSelecionados.contains(pacienteId);

            pacienteAtualizado.put("needsHospital", precisaHospital);
            vitimasAtualizadas.add(pacienteAtualizado);
        }

        occurrence.setVictims(vitimasAtualizadas);


        if (!transporteImediato && !tratamentoLocal) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Conduta inválida"
            );
        }

        if (transporteImediato) {
            if (dto.hospital() == null || dto.hospital().isBlank()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "O hospital é obrigatório para transporte imediato"
                );
            }

            Hospital hospital = hospitalRepository.findById(dto.hospital())
                    .filter(Hospital::isAtivo)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Hospital não encontrado ou inativo"
                    ));

            Hospital.Endereco endereco = hospital.getEndereco();

            if (endereco == null || endereco.getLogradouro() == null ||
                    endereco.getMunicipio() == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "O hospital não possui endereço cadastrado"
                );
            }

            String localizacao = String.join(", ",
                    endereco.getLogradouro(),
                    endereco.getNumero() != null ? endereco.getNumero() : "S/N",
                    endereco.getBairro() != null ? endereco.getBairro() : "",
                    endereco.getMunicipio(),
                    endereco.getEstado() != null ? endereco.getEstado() : ""
            );

            occurrence.setHospital(hospital.getNome());
            occurrence.setHospitalLocation(localizacao);
        } else {
            occurrence.setHospital(null);
            occurrence.setHospitalLocation(null);
        }

        occurrence.setConclusionType(conduta);

        Occurrence salva = occurrenceRepository.save(occurrence);

        // Descobre o identificador da ambulância vinculado à ocorrência.
        String identificador = salva.getAmbulanceID();

        if (identificador == null || identificador.isBlank()) {
            if (salva.getDespacho() != null) {
                identificador = salva.getDespacho().getAmbulanciaId();
            }
        }

        if (identificador == null || identificador.isBlank()) {
            Ambulance ambPorOcorrencia = ambulanceRepository.findAll().stream()
                    .filter(a -> salva.getId().equals(a.getOccurrenceId()))
                    .findFirst()
                    .orElse(null);

            if (ambPorOcorrencia != null) {
                identificador = ambPorOcorrencia.getPlaca();
            }
        }

        if (identificador != null && !identificador.isBlank()) {
            Ambulance ambulance = buscarAmbulanciaPorIdentificador(identificador);

            String placaAmbulancia = (ambulance != null && ambulance.getPlaca() != null)
                    ? ambulance.getPlaca()
                    : identificador.replaceFirst("^AMB-", "").trim();

            try {
                String jsonPayload = objectMapper.writeValueAsString(salva);

                ambulanceWebSocketHandler.sendToAmbulance(
                        placaAmbulancia,
                        jsonPayload
                );

                System.out.println(
                        "[WS] Notificação de conduta enviada via WebSocket para ambulância "
                        + placaAmbulancia
                );
            } catch (Exception e) {
                System.err.println(
                        "[WS] Erro ao enviar notificação de conduta via WebSocket para ambulância "
                        + placaAmbulancia + ": " + e.getMessage()
                );
            }
        }

        return salva;
    }

    /**
     * Registra o abandono de cena pela vítima.
     *
     * Encerra a ocorrência, disponibiliza a ambulância,
     * remove o vínculo operacional e notifica TARM, MR e RO.
     *
     * @param id ID da ocorrência.
     * @return Ocorrência encerrada.
     */
    public Occurrence abandonarCena(String id, String descricao) {
        Occurrence occurrence = buscarPorId(id);

        if (occurrence.getStatus() != StatusOcorrencia.EM_ATENDIMENTO) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "A ocorrência não está em atendimento"
            );
        }

        Ambulance ambulance = ambulanceRepository.findAll().stream()
            .filter(a -> occurrence.getId().equals(a.getOccurrenceId()))
            .findFirst()
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Nenhuma ambulância vinculada à ocorrência"
            ));

        LocalDateTime agora = LocalDateTime.now();

        // Encerra a ocorrência por abandono de cena da vítima.
        occurrence.setStatus(StatusOcorrencia.ABANDONO_CENA);
        occurrence.setOccurrenceType("COMPLETED");
        occurrence.setDataHoraAbandonoCena(agora);
        occurrence.setDataHoraFechamento(agora);

        occurrence.setMotivoAbandonoCena(descricao.trim());

        // Libera a ambulância para novos atendimentos.
        ambulance.setOccurrenceId(null);
        ambulance.setStatus(AmbulanceStatus.available);

        Occurrence salva = occurrenceRepository.save(occurrence);
        ambulanceRepository.save(ambulance);

        try {
            Map<String, Object> mensagem = new LinkedHashMap<>();

            mensagem.put("tipo", "ABANDONO_CENA");
            mensagem.put("ocorrenciaId", salva.getId());
            mensagem.put("numeroEmergencia", salva.getNumeroEmergencia());
            mensagem.put("dataHora", agora.toString());
            mensagem.put("motivoAbandono", salva.getMotivoAbandonoCena());
            mensagem.put("placaAmbulancia", ambulance.getPlaca());
            mensagem.put("status", salva.getStatus().name());

            cruWebSocketHandler.notificarAbandonoCena(
                objectMapper.writeValueAsString(mensagem)
            );

            // Atualiza também o painel de ambulâncias do RO.
            cruWebSocketHandler.notificarAtualizacaoPainelRo(
                "{\"tipo\":\"ATUALIZAR_PAINEL_RO\"}"
            );

        } catch (Exception e) {
            System.err.println(
                "[WS CRU] Erro ao notificar abandono de cena: "
                    + e.getMessage()
            );
        }

        return salva;
    }

    /**
     * Lista as emergências de cobrança associadas a uma ocorrência original.
     *
     * @param id ID da ocorrência original.
     * @return Lista de cobranças ordenadas pela data de abertura.
     */
    public List<Occurrence> listarCobrancas(String id) {
        buscarPorId(id);

        return occurrenceRepository
            .findByOcorrenciaAssociadaIdOrderByDataHoraAberturaDesc(id)
            .stream()
            .filter(occurrence -> {
                String tipo = occurrence.getTipoLigacao();

                return tipo != null && (tipo.toUpperCase().contains("COBRANÇA") || tipo.toUpperCase().contains("COBRANCA"));
            })
            .toList();
    }

    /**
     * Busca a solicitação de desistência associada a uma ocorrência original.
     *
     * @param id ID da ocorrência original.
     * @return Solicitação de desistência, ou null caso não exista.
     */
    public Occurrence buscarDesistencia(String id) {
        buscarPorId(id);

        return occurrenceRepository
            .findByOcorrenciaAssociadaIdOrderByDataHoraAberturaDesc(id)
            .stream()
            .filter(occurrence -> {
                String tipo = occurrence.getTipoLigacao();

                return tipo != null &&
                    (tipo.toUpperCase().contains("DESISTÊNCIA") ||
                    tipo.toUpperCase().contains("DESISTENCIA"));
            })
            .findFirst()
            .orElse(null);
    }

    /**
     * Localiza a ambulância a partir do identificador recebido no despacho.
     * O identificador pode ser:
     * 1. A placa com prefixo de exibição (ex: "AMB-ABC1D23")
     * 2. A placa pura (ex: "ABC1D23")
     * 3. O ID do documento no banco
     */
    private Ambulance buscarAmbulanciaPorIdentificador(String identificadorAmbulancia) {
        if (identificadorAmbulancia == null || identificadorAmbulancia.isBlank()) {
            return null;
        }

        String textoIdentificador = identificadorAmbulancia.trim();
        String possivelPlaca = textoIdentificador.replaceFirst("^AMB-", "").trim();

        // 1. Tenta buscar pela placa sem o prefixo visual "AMB-"
        Ambulance ambulance = ambulanceRepository.findByplaca(possivelPlaca);
        if (ambulance != null) {
            return ambulance;
        }

        // 2. Tenta buscar pela placa exatamente como informada
        ambulance = ambulanceRepository.findByplaca(textoIdentificador);
        if (ambulance != null) {
            return ambulance;
        }

        // 3. Tenta buscar pelo ID do documento
        return ambulanceRepository.findByid(textoIdentificador);
    }

    /**
     * Registra o despacho de ambulância (Rádio Operador no Web).
     */
    public Occurrence despachar(String id, Despacho despacho) {
        Occurrence occurrence = buscarPorId(id);

        if (despacho == null || despacho.getAmbulanciaId() == null || despacho.getAmbulanciaId().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O identificador da ambulância é obrigatório para o despacho.");
        }

        String identificadorAmbulancia = despacho.getAmbulanciaId().trim();
        Ambulance ambulance = buscarAmbulanciaPorIdentificador(identificadorAmbulancia);

        if (ambulance == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Ambulância '" + identificadorAmbulancia + "' não encontrada.");
        }

        String placaAmbulancia = ambulance.getPlaca();

        // 1. Verifica se a ambulância já está vinculada a outra ocorrência em seu próprio registro
        if (ambulance.getOccurrenceId() != null && !ambulance.getOccurrenceId().isBlank() && !ambulance.getOccurrenceId().equals(occurrence.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A ambulância " + placaAmbulancia + " já está vinculada a outra ocorrência em andamento.");
        }

        // 2. Verifica se a ambulância possui status diferente de 'available'
        if (ambulance.getStatus() != null && ambulance.getStatus() != AmbulanceStatus.available) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A ambulância " + placaAmbulancia + " não está disponível (status: " + ambulance.getStatus() + ").");
        }

        // 3. Verifica se existe outra ocorrência ativa no sistema já empenhada para esta ambulância
        List<StatusOcorrencia> encerradas = List.of(
            StatusOcorrencia.FINALIZADA,
            StatusOcorrencia.CANCELADA,
            StatusOcorrencia.DESISTENCIA,
            StatusOcorrencia.ATENDIMENTO_REALIZADO,
            StatusOcorrencia.MR_ORIENTOU,
            StatusOcorrencia.ATENDIDO_POR_OUTRO_ORGAO,
            StatusOcorrencia.AGUARDANDO_FINALIZACAO,
            StatusOcorrencia.ABANDONO_CENA
        );
        boolean jaEmpenhada = occurrenceRepository.findAll().stream()
            .filter(o -> !encerradas.contains(o.getStatus()))
            .filter(o -> !o.getId().equals(occurrence.getId()))
            .anyMatch(o -> placaAmbulancia.equalsIgnoreCase(o.getAmbulanceID()) ||
                           (o.getDespacho() != null && placaAmbulancia.equalsIgnoreCase(o.getDespacho().getAmbulanciaId())));

        if (jaEmpenhada) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A ambulância " + placaAmbulancia + " já está empenhada em outra ocorrência ativa.");
        }

        if (despacho.getHorarioDespacho() == null) {
            despacho.setHorarioDespacho(LocalDateTime.now());
        }

        occurrence.setDespacho(despacho);
        occurrence.setStatus(StatusOcorrencia.EM_ATENDIMENTO);
        occurrence.setAmbulanceID(placaAmbulancia);
        occurrence.setOccurrenceType("NEW");
        if (occurrence.getTimeOfOccurrence() == null) {
            occurrence.setTimeOfOccurrence(LocalDateTime.now().toString());
        }

        Occurrence salva = occurrenceRepository.save(occurrence);

        // Vincula a ocorrência à ambulância no banco (status da ambulância aguarda o aceite no popup mobile)
        ambulance.setOccurrenceId(salva.getId());
        ambulanceRepository.save(ambulance);

        // Notifica a ambulância em tempo real via WebSocket
        try {
            String jsonPayload = objectMapper.writeValueAsString(salva);
            ambulanceWebSocketHandler.sendToAmbulance(placaAmbulancia, jsonPayload);
            System.out.println("[WS] Notificação de despacho enviada via WebSocket para ambulância " + placaAmbulancia);
        } catch (Exception e) {
            System.err.println("[WS] Erro ao enviar notificação de despacho para ambulância " + placaAmbulancia + ": " + e.getMessage());
        }

        // Atualiza a lista de emergências ativas do TARM após o empenho.
        try {
            Map<String, Object> mensagem = new LinkedHashMap<>();

            mensagem.put("tipo", "ATUALIZAR_EMERGENCIAS_TARM");
            mensagem.put("ocorrenciaId", salva.getId());
            mensagem.put("status", salva.getStatus().name());

            cruWebSocketHandler.notificarAtualizacaoEmergenciasTarm(
                objectMapper.writeValueAsString(mensagem)
            );

            System.out.println(
                "[WS CRU] Ambulância empenhada. Atualização enviada ao TARM: "
                    + salva.getId()
            );

        } catch (Exception e) {
            System.err.println(
                "[WS CRU] Erro ao atualizar TARM após empenho: "
                    + e.getMessage()
            );
        }

        // Atualiza a lista de emergências do MR após o empenho da ambulância.
        try {
            Map<String, Object> mensagem = new LinkedHashMap<>();

            mensagem.put("tipo", "ATUALIZAR_EMERGENCIAS_MR");
            mensagem.put("ocorrenciaId", salva.getId());
            mensagem.put("status", salva.getStatus().name());

            cruWebSocketHandler.notificarAtualizacaoEmergenciasMr(
                objectMapper.writeValueAsString(mensagem)
            );

            System.out.println(
                "[WS CRU] Ambulância empenhada. Atualização enviada ao MR: "
                    + salva.getId()
            );

        } catch (Exception e) {
            System.err.println(
                "[WS CRU] Erro ao atualizar MR após empenho: "
                    + e.getMessage()
            );
        }

        return salva;
    }

    /**
     * Atualização parcial da ocorrência pela ambulância (Mobile).
     */
    public Occurrence patch(String placa, OccurrenceDTO dto) {
        // 1. Busca a ambulância pela placa
        Ambulance ambulance = ambulanceRepository.findByplaca(placa);
        if (ambulance == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Ambulância não encontrada");
        }

        // 2. Extrai o occurrenceId vinculado à ambulância
        String occurrenceId = ambulance.getOccurrenceId();
        if (occurrenceId == null || occurrenceId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Nenhuma ocorrência atribuída a esta ambulância");
        }

        // 3. Busca a ocorrência pelo ID extraído
        Occurrence occurrence = occurrenceRepository.findById(occurrenceId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ocorrência não encontrada"));

        // 4. Atualiza os campos do DTO

        boolean riscoRelatadoAgora = false;

        if (dto.inability() != null && dto.status() != null && dto.status() != StatusOcorrencia.RISCO_RELATADO) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "O relato de risco não pode alterar o status para outro valor"
            );
        }

        if (dto.inability() != null) {

            String relato = dto.inability().trim();

            if (relato.isBlank()) {
                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "O relato do risco é obrigatório"
                );
            }

            if (occurrence.getStatus() != StatusOcorrencia.EM_ATENDIMENTO) {
                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A ocorrência não está em atendimento"
                );
            }

            occurrence.setReportInability(relato);

            RiscoRelatado risco = new RiscoRelatado();
            risco.setDataHoraRelato(LocalDateTime.now());

            occurrence.setRiscoRelatado(risco);
            occurrence.setStatus(StatusOcorrencia.RISCO_RELATADO);

            occurrence.setAmbulanceID(null);

            if (occurrence.getDespacho() != null) {
                occurrence.getDespacho().setAmbulanciaId(null);
            }

            ambulance.setOccurrenceId(null);
            ambulance.setStatus(AmbulanceStatus.available);

            riscoRelatadoAgora = true;
        }

        if (dto.victims() != null) {
            occurrence.setVictims(dto.victims());
        }

        // Registra a conclusão da triagem realizada pela ambulância.
        boolean triagemConcluidaAgora = false;

        if (Boolean.TRUE.equals(dto.triageCompleted())
                && !occurrence.isTriageCompleted()) {

            if (occurrence.getConclusionType() != null
                    && !occurrence.getConclusionType().isBlank()) {
                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A conduta médica já foi definida"
                );
            }

            occurrence.setTriageCompleted(true);
            triagemConcluidaAgora = true;
        }

        if (dto.conclusionType() != null) {
            occurrence.setConclusionType(dto.conclusionType());
        }

        if (dto.hospital() != null) {
            occurrence.setHospital(dto.hospital());
        }

        if (dto.hospitalLocation() != null) {
            occurrence.setHospitalLocation(dto.hospitalLocation());
        }

        if (dto.occurrenceType() != null) {
            occurrence.setOccurrenceType(dto.occurrenceType());
        }

        if (dto.address() != null) {
            occurrence.setAddress(dto.address());
        }

        if (dto.emergencyMotive() != null) {
            occurrence.setEmergencyMotive(dto.emergencyMotive());
        }

        if (dto.emergencyNature() != null) {
            occurrence.setEmergencyNature(dto.emergencyNature());
        }

        if (dto.observations() != null) {
            occurrence.setObservations(dto.observations());
        }

        if (dto.cancelamento() != null) {
            occurrence.setCancelamento(dto.cancelamento());
            occurrence.setStatus(StatusOcorrencia.CANCELADA);
            occurrence.setOccurrenceType("CANCELLED");
            if (occurrence.getDataHoraFechamento() == null) {
                occurrence.setDataHoraFechamento(LocalDateTime.now());
            }

            ambulance.setOccurrenceId(null);
            ambulance.setStatus(AmbulanceStatus.available);
            ambulanceRepository.save(ambulance);
        } else if (dto.status() == StatusOcorrencia.CANCELADA) {
            occurrence.setStatus(StatusOcorrencia.CANCELADA);
            occurrence.setOccurrenceType("CANCELLED");
            if (occurrence.getDataHoraFechamento() == null) {
                occurrence.setDataHoraFechamento(LocalDateTime.now());
            }

            ambulance.setOccurrenceId(null);
            ambulance.setStatus(AmbulanceStatus.available);
            ambulanceRepository.save(ambulance);
        } else if (dto.status() != null) {
            occurrence.setStatus(dto.status());
            if (dto.status() == StatusOcorrencia.FINALIZADA ||
                dto.status() == StatusOcorrencia.ATENDIMENTO_REALIZADO) {
                if (occurrence.getDataHoraFechamento() == null) {
                    occurrence.setDataHoraFechamento(LocalDateTime.now());
                }
                ambulance.setOccurrenceId(null);
                ambulance.setStatus(AmbulanceStatus.available);
                ambulanceRepository.save(ambulance);
            }
        }

        Occurrence salva = occurrenceRepository.save(occurrence);

        if (riscoRelatadoAgora) {
            ambulanceRepository.save(ambulance);

            try {
                Map<String, Object> mensagem = new LinkedHashMap<>();

                mensagem.put("tipo", "RISCO_RELATADO");
                mensagem.put("ocorrenciaId", salva.getId());
                mensagem.put("numeroEmergencia", salva.getNumeroEmergencia());
                mensagem.put("relato", salva.getReportInability());
                mensagem.put(
                    "dataHoraRelato",
                    salva.getRiscoRelatado().getDataHoraRelato().toString()
                );

                cruWebSocketHandler.notificarRiscoRelatado(
                    objectMapper.writeValueAsString(mensagem)
                );

            } catch (Exception e) {
                System.err.println(
                    "[WS CRU] Erro ao notificar risco relatado: " + e.getMessage()
                );
            }
        }

        if (triagemConcluidaAgora) {
            try {
                Map<String, Object> mensagem = new LinkedHashMap<>();
                mensagem.put("tipo", "TRIAGEM_CONCLUIDA");
                mensagem.put("ocorrenciaId", salva.getId());
                mensagem.put("triageCompleted", true);

                cruWebSocketHandler.notificarTriagemConcluida(
                    objectMapper.writeValueAsString(mensagem)
                );

                System.out.println(
                    "[WS CRU] Triagem concluída na ocorrência " + salva.getId()
                );
            } catch (Exception e) {
                System.err.println(
                    "[WS CRU] Erro ao notificar triagem concluída: "
                        + e.getMessage()
                );
            }
        }

        return salva;
    }

    /**
     * Libera a ambulância após a confirmação do Rádio Operador.
     * A ocorrência permanece aguardando finalização pelo Médico Regulador.
     *
     * @param id ID da ocorrência.
     * @return Ocorrência atualizada.
     */
    public Occurrence liberarAmbulanciaPeloRo(String id) {
        Occurrence occurrence = buscarPorId(id);

        if (occurrence.getStatus() != StatusOcorrencia.EM_ATENDIMENTO) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "A ocorrência não está em atendimento"
            );
        }

        Ambulance ambulance = ambulanceRepository.findAll().stream()
            .filter(a -> occurrence.getId().equals(a.getOccurrenceId()))
            .findFirst()
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Nenhuma ambulância vinculada à ocorrência"
            ));

        if (ambulance.getStatus() != AmbulanceStatus.awaitingRadioOperator) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "A ambulância ainda não está aguardando liberação do RO"
            );
        }

        // A ocorrência permanece ativa, mas não depende mais da ambulância.
        occurrence.setStatus(StatusOcorrencia.AGUARDANDO_FINALIZACAO);
        occurrence.setOccurrenceType("ONGOING");

        // A ambulância inicia o reabastecimento sem vínculo operacional.
        ambulance.setStatus(AmbulanceStatus.replenishingMaterials);
        ambulance.setOccurrenceId(null);

        Occurrence salva = occurrenceRepository.save(occurrence);
        ambulanceRepository.save(ambulance);

        // Atualiza a lista do TARM após a liberação pelo RO.
        try {
            Map<String, Object> mensagem = new LinkedHashMap<>();

            mensagem.put("tipo", "ATUALIZAR_EMERGENCIAS_TARM");
            mensagem.put("ocorrenciaId", salva.getId());
            mensagem.put("status", salva.getStatus().name());

            cruWebSocketHandler.notificarAtualizacaoEmergenciasTarm(
                objectMapper.writeValueAsString(mensagem)
            );

            System.out.println(
                "[WS CRU] Ambulância liberada. Atualização enviada ao TARM: "
                    + salva.getId()
            );

        } catch (Exception e) {
            System.err.println(
                "[WS CRU] Erro ao atualizar TARM após liberação: "
                    + e.getMessage()
            );
        }

        try {
            Map<String, Object> mensagemMr = new LinkedHashMap<>();

            mensagemMr.put("tipo", "AGUARDANDO_FINALIZACAO_MR");
            mensagemMr.put("ocorrenciaId", salva.getId());
            mensagemMr.put("status", salva.getStatus().name());

            cruWebSocketHandler.notificarAguardandoFinalizacaoMr(
                objectMapper.writeValueAsString(mensagemMr)
            );

            Map<String, Object> mensagemAmbulancia = new LinkedHashMap<>();

            mensagemAmbulancia.put("tipo", "AMBULANCIA_LIBERADA_RO");
            mensagemAmbulancia.put("ocorrenciaId", salva.getId());
            mensagemAmbulancia.put(
                "statusAmbulancia",
                AmbulanceStatus.replenishingMaterials.name()
            );

            ambulanceWebSocketHandler.sendToAmbulance(
                ambulance.getPlaca(),
                objectMapper.writeValueAsString(mensagemAmbulancia)
            );

        } catch (Exception e) {
            System.err.println(
                "[WS] Erro ao notificar liberação da ambulância: "
                    + e.getMessage()
            );
        }

        return salva;
    }

    /**
     * Finaliza uma ocorrência após a liberação da ambulância.
     * Não modifica o status ou vínculo de nenhuma ambulância.
     *
     * Notifica TARM e RO para atualizarem suas listas em tempo real.
     *
     * @param id ID da ocorrência.
     * @return Ocorrência finalizada.
     */
    public Occurrence finalizarAtendimentoPeloMr(String id) {
        Occurrence occurrence = buscarPorId(id);

        if (occurrence.getStatus() != StatusOcorrencia.AGUARDANDO_FINALIZACAO) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "A ocorrência não está aguardando finalização"
            );
        }

        occurrence.setStatus(StatusOcorrencia.ATENDIMENTO_REALIZADO);
        occurrence.setOccurrenceType("COMPLETED");
        occurrence.setDataHoraFechamento(LocalDateTime.now());

        Occurrence salva = occurrenceRepository.save(occurrence);

        try {
            Map<String, Object> mensagem = new LinkedHashMap<>();

            mensagem.put("tipo", "EMERGENCIA_FINALIZADA");
            mensagem.put("ocorrenciaId", salva.getId());
            mensagem.put("numeroEmergencia", salva.getNumeroEmergencia());
            mensagem.put("status", salva.getStatus().name());

            cruWebSocketHandler.notificarEmergenciaFinalizada(
                objectMapper.writeValueAsString(mensagem)
            );

            System.out.println(
                "[WS CRU] Emergência finalizada. Atualização enviada ao TARM e RO: "
                    + salva.getId()
            );

        } catch (Exception e) {
            System.err.println(
                "[WS CRU] Erro ao notificar finalização da emergência: "
                    + e.getMessage()
            );
        }

        return salva;
    }

    /**
     * Busca a ocorrência em andamento da ambulância (Mobile).
     */
    public Occurrence getByPlaca(String placa) {
        // 1. Busca a ambulância pela placa
        Ambulance ambulance = ambulanceRepository.findByplaca(placa);
        if (ambulance == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Ambulância não encontrada");
        }

        // 2. Extrai o occurrenceId vinculado à ambulância
        String occurrenceId = ambulance.getOccurrenceId();
        if (occurrenceId == null || occurrenceId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Nenhuma ocorrência atribuída a esta ambulância");
        }

        // 3. Busca a ocorrência pelo ID extraído
        Occurrence occurrence = occurrenceRepository.findById(occurrenceId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ocorrência não encontrada"));

        // 4. Se a ocorrência já estiver encerrada, não possui mais ocorrência em andamento
        List<StatusOcorrencia> encerradas = List.of(
            StatusOcorrencia.FINALIZADA,
            StatusOcorrencia.CANCELADA,
            StatusOcorrencia.DESISTENCIA,
            StatusOcorrencia.ATENDIMENTO_REALIZADO,
            StatusOcorrencia.MR_ORIENTOU,
            StatusOcorrencia.ATENDIDO_POR_OUTRO_ORGAO,
            StatusOcorrencia.ABANDONO_CENA
        );
        if (encerradas.contains(occurrence.getStatus())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Ambulância disponível, nenhuma ocorrência em andamento");
        }

        return occurrence;
    }

    public Occurrence cancelarPeloMr(
        String id,
        String gravidade,
        String motivo,
        String descricao,
        String medicoId) {

        Occurrence occurrence = buscarPorId(id);

        if (motivo == null || motivo.isBlank() ||
                descricao == null || descricao.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Motivo e descrição são obrigatórios"
            );
        }

        if (occurrence.getStatus() != StatusOcorrencia.EM_REGULACAO) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A ocorrência não está aguardando regulação"
            );
        }

        boolean apenasOrientacao = motivo.trim().equals(
                "Solicitante foi apenas orientado por baixa gravidade da emergência"
        );

        occurrence.setStatus(
                apenasOrientacao
                        ? StatusOcorrencia.MR_ORIENTOU
                        : StatusOcorrencia.CANCELADA
        );

        if (gravidade != null && !gravidade.isBlank()) {
            RegulacaoMedica regulacao = occurrence.getRegulacaoMedica();

            if (regulacao == null) {
                regulacao = new RegulacaoMedica();
            }

            if (regulacao.getId() == null || regulacao.getId().isBlank()) {
                regulacao.setId(UUID.randomUUID().toString());
            }

            if (regulacao.getMedicoId() == null || regulacao.getMedicoId().isBlank()) {
                regulacao.setMedicoId(medicoId);
            }

            if (regulacao.getInicio() == null) {
                regulacao.setInicio(LocalDateTime.now());
            }

            regulacao.setClassificacaoRisco(gravidade.toUpperCase());
            regulacao.setPrecisaAmbulancia(false);
            regulacao.setTipoAmbulancia(null);

            occurrence.setRegulacaoMedica(regulacao);
        }

        Cancelamento cancelamento = new Cancelamento();
        cancelamento.setMotivo(motivo.trim());
        cancelamento.setDescricao(descricao.trim());

        occurrence.setCancelamento(cancelamento);
        occurrence.setDataHoraFechamento(LocalDateTime.now());

        Occurrence salva = occurrenceRepository.save(occurrence);

        // Atualiza a lista de emergências ativas do TARM
        // após o cancelamento realizado pelo MR.
        try {
            Map<String, Object> mensagem = new LinkedHashMap<>();

            mensagem.put("tipo", "ATUALIZAR_EMERGENCIAS_TARM");
            mensagem.put("ocorrenciaId", salva.getId());
            mensagem.put("status", salva.getStatus().name());

            cruWebSocketHandler.notificarAtualizacaoEmergenciasTarm(
                objectMapper.writeValueAsString(mensagem)
            );

            System.out.println(
                "[WS CRU] Emergência cancelada pelo MR. Atualização enviada ao TARM: "
                    + salva.getId()
                    + " | Status: " + salva.getStatus().name()
            );

        } catch (Exception e) {
            System.err.println(
                "[WS CRU] Erro ao atualizar TARM após cancelamento pelo MR: "
                    + e.getMessage()
            );
        }

        return salva;
    }

    /**
     * Cria uma atualização com os dados da cobrança.
     */
    private AtualizacaoOcorrencia criarAtualizacaoCobranca(TriagemTarm triagem) {
        if (triagem == null) {
            return null;
        }

        List<CampoAtualizado> campos = new ArrayList<>();

        adicionarCampo(campos, "triagemTarm.falaDoPaciente", triagem.getFalaDoPaciente());
        adicionarCampo(campos, "triagemTarm.consegueFalar", triagem.getConsegueFalar());
        adicionarCampo(campos, "triagemTarm.mexeOsBracos", triagem.getMexeOsBracos());
        adicionarCampo(campos, "triagemTarm.mexeAsPernas", triagem.getMexeAsPernas());
        adicionarCampo(campos, "triagemTarm.respiracaoPaciente", triagem.getRespiracaoPaciente());
        adicionarCampo(campos, "triagemTarm.estaComFaltaDeAr", triagem.getEstaComFaltaDeAr());
        adicionarCampo(campos, "triagemTarm.corPeleNormal", triagem.getCorPeleNormal());
        adicionarCampo(campos, "triagemTarm.peleQuenteOuFria", triagem.getPeleQuenteOuFria());
        adicionarCampo(campos, "triagemTarm.estaSangrando", triagem.getEstaSangrando());
        adicionarCampo(campos, "triagemTarm.quantoOndeSangrando", triagem.getQuantoOndeSangrando());
        adicionarCampo(campos, "triagemTarm.queixasAdicionais", triagem.getQueixasAdicionais());

        if (campos.isEmpty()) {
            return null;
        }

        return new AtualizacaoOcorrencia(
                "TARM",
                LocalDateTime.now(),
                campos
        );
    }

    /**
     * Adiciona campos preenchidos à lista de atualizações.
     */
    private void adicionarCampo(
            List<CampoAtualizado> campos,
            String nomeCampo,
            String valor) {

        if (valor != null && !valor.isBlank()) {
            campos.add(new CampoAtualizado(nomeCampo, valor));
        }
    }

    /**
     * Registra o acionamento de outro órgão após um risco relatado
     * pela equipe da ambulância e encerra a ocorrência.
     *
     * @param id ID da ocorrência.
     * @param orgaoAcionado Órgão responsável pelo atendimento.
     * @param retornoOrgao Retorno informado pelo órgão acionado.
     * @return Ocorrência encerrada.
     */
    public Occurrence finalizarRiscoRelatado(
            String id,
            String orgaoAcionado,
            String retornoOrgao) {

        Occurrence occurrence = buscarPorId(id);

        if (occurrence.getStatus() != StatusOcorrencia.RISCO_RELATADO) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "A ocorrência não possui um risco relatado pendente"
            );
        }

        if (orgaoAcionado == null || orgaoAcionado.isBlank()
                || retornoOrgao == null || retornoOrgao.isBlank()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "O órgão acionado e o retorno são obrigatórios"
            );
        }

        RiscoRelatado risco = occurrence.getRiscoRelatado();

        if (risco == null) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Os dados do risco relatado não foram encontrados"
            );
        }

        LocalDateTime agora = LocalDateTime.now();

        risco.setOrgaoAcionado(orgaoAcionado.trim());
        risco.setRetornoOrgao(retornoOrgao.trim());
        risco.setDataHoraEncerramento(agora);

        occurrence.setRiscoRelatado(risco);
        occurrence.setStatus(StatusOcorrencia.ATENDIDO_POR_OUTRO_ORGAO);
        occurrence.setDataHoraFechamento(agora);

        return occurrenceRepository.save(occurrence);
    }

    /**
     * Registra a data e hora da finalização da passagem do caso
     * no hospital pela equipe da ambulância.
     *
     * @param placa Placa da ambulância autenticada.
     * @return Ocorrência atualizada.
     */
    public Occurrence finalizarPassagemCaso(String placa) {
        Ambulance ambulance = ambulanceRepository.findByplaca(placa);

        if (ambulance == null) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Ambulância não encontrada"
            );
        }

        String occurrenceId = ambulance.getOccurrenceId();

        if (occurrenceId == null || occurrenceId.isBlank()) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Nenhuma ocorrência vinculada à ambulância"
            );
        }

        Occurrence occurrence = buscarPorId(occurrenceId);

        if (occurrence.getHorarioPassagemCaso() == null) {
            occurrence.setHorarioPassagemCaso(LocalDateTime.now());
            occurrence = occurrenceRepository.save(occurrence);
        }

        return occurrence;
    }

    /**
     * Notifica a desistência de uma ocorrência via WebSocket.
     */
    private void notificarDesistencia(Occurrence original, String motivo) {
        try {
            String apelido = original.getTriagemTarm() != null
                    ? original.getTriagemTarm().getApelido()
                    : null;

            if (apelido == null || apelido.isBlank()) {
                apelido = original.getEmergencyMotive();
            }

            if (apelido == null || apelido.isBlank()) {
                apelido = "Não informado";
            }

            Map<String, Object> mensagem = new LinkedHashMap<>();
            mensagem.put("tipo", "DESISTENCIA");
            mensagem.put("ocorrenciaOriginalId", original.getId());
            mensagem.put("solicitacaoCancelada", apelido);
            mensagem.put("dataHora", original.getDataHoraAbertura() != null ? original.getDataHoraAbertura().toString() : null);
            mensagem.put("motivoCancelamento", motivo);

            cruWebSocketHandler.notificarDesistencia(
                    objectMapper.writeValueAsString(mensagem)
            );

        } catch (Exception e) {
            System.out.println(
                    "[WS CRU] Erro ao notificar desistência: " + e.getMessage()
            );
        }
    }

    /**
     * Reserva um ID e número de emergência para uma nova ocorrência.
     */
    public Map<String, String> reservarId(String usuarioId) {
        synchronized (bloqueioRegistro) {
            String id;
            String numero;

            do {
                id = new ObjectId().toHexString();
                numero = id.substring(id.length() - 8).toUpperCase();
            } while (
                occurrenceRepository.existsById(id) ||
                idsReservados.containsKey(id) ||
                numeroJaUtilizado(numero) ||
                numeroReservado(numero)
            );

            idsReservados.put(id, usuarioId);

            return Map.of(
                "id", id,
                "numeroEmergencia", numero
            );
        }
    }

    private boolean numeroJaUtilizado(String numero) {
        return occurrenceRepository.findAll().stream()
                .anyMatch(o -> numero.equalsIgnoreCase(o.getNumeroEmergencia()));
    }

    private boolean numeroReservado(String numero) {
        return idsReservados.keySet().stream()
                .anyMatch(id -> id.substring(id.length() - 8)
                        .equalsIgnoreCase(numero));
    }

    public void descartarId(String id, String usuarioId) {
        synchronized (bloqueioRegistro) {
            idsReservados.remove(id, usuarioId);
        }
    }
}
