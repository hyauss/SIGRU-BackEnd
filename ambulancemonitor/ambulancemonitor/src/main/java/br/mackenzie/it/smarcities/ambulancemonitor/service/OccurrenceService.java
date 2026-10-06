package br.mackenzie.it.smarcities.ambulancemonitor.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.regex.Pattern;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import br.mackenzie.it.smarcities.ambulancemonitor.dto.NovaOcorrenciaTarmDTO;
import br.mackenzie.it.smarcities.ambulancemonitor.dto.OccurrenceDTO;
import br.mackenzie.it.smarcities.ambulancemonitor.model.Ambulance;
import br.mackenzie.it.smarcities.ambulancemonitor.model.Occurrence;
import br.mackenzie.it.smarcities.ambulancemonitor.model.RegulacaoMedica;
import br.mackenzie.it.smarcities.ambulancemonitor.model.Despacho;
import br.mackenzie.it.smarcities.ambulancemonitor.model.Enums.AmbulanceStatus;
import br.mackenzie.it.smarcities.ambulancemonitor.model.Enums.StatusOcorrencia;
import br.mackenzie.it.smarcities.ambulancemonitor.repository.AmbulanceRepository;
import br.mackenzie.it.smarcities.ambulancemonitor.repository.OccurrenceRepository;

@Service
public class OccurrenceService {

    private final OccurrenceRepository occurrenceRepository;
    private final AmbulanceRepository ambulanceRepository;

    public OccurrenceService(OccurrenceRepository occurrenceRepository, AmbulanceRepository ambulanceRepository) {
        this.occurrenceRepository = occurrenceRepository;
        this.ambulanceRepository = ambulanceRepository;
    }

    /**
     * Cria uma nova ocorrência vinda da interface Web do TARM.
     */
    public Occurrence criarOcorrenciaTarm(NovaOcorrenciaTarmDTO dto) {
        Occurrence occurrence = new Occurrence();
        occurrence.setDataHoraAbertura(LocalDateTime.now());
        occurrence.setOccurrenceType("NEW");
        occurrence.setTipoLigacao(dto.getTipoLigacao());
        occurrence.setSolicitante(dto.getSolicitante());
        occurrence.setLocalizacao(dto.getLocalizacao());
        occurrence.setTriagemTarm(dto.getTriagemTarm());
        occurrence.setCancelamento(dto.getCancelamento());

        // Define o status inicial dependendo do tipo da ligação
        if (dto.getCancelamento() != null) {
            occurrence.setStatus(StatusOcorrencia.CANCELADA);
        } else {
            String tipo = dto.getTipoLigacao() != null ? dto.getTipoLigacao().toUpperCase() : "";
            if (tipo.contains("TROTE") || tipo.contains("ENGANO") || tipo.contains("INFORMAÇÕES") || tipo.contains("ORIENTAÇÃO") || tipo.contains("COBRANÇA") || tipo.contains("DESISTÊNCIA")) {
                occurrence.setStatus(StatusOcorrencia.FINALIZADA);
            } else if (tipo.contains("ATENDIMENTO") || tipo.contains("AMV")) {
                occurrence.setStatus(StatusOcorrencia.EM_REGULACAO);
            } else {
                occurrence.setStatus(StatusOcorrencia.ABERTA);
            }
        }

        return occurrenceRepository.save(occurrence);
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
        List<StatusOcorrencia> encerradas = List.of(StatusOcorrencia.FINALIZADA, StatusOcorrencia.CANCELADA);
        return occurrenceRepository.findByStatusNotInOrderByDataHoraAberturaDesc(encerradas);
    }

    /**
     * Lista histórico de ocorrências encerradas (Finalizadas ou Canceladas).
     */
    public List<Occurrence> listarHistorico() {
        List<StatusOcorrencia> encerradas = List.of(StatusOcorrencia.FINALIZADA, StatusOcorrencia.CANCELADA);
        return occurrenceRepository.findByStatusInOrderByDataHoraAberturaDesc(encerradas);
    }

    /**
     * Lista ocorrências relevantes para o Médico Regulador.
     */
    public List<Occurrence> listarParaRegulacaoMedica() {
        List<StatusOcorrencia> regulacao = List.of(
            StatusOcorrencia.EM_REGULACAO,
            StatusOcorrencia.AGUARDANDO_DESPACHO,
            StatusOcorrencia.EM_ATENDIMENTO
        );
        return occurrenceRepository.findByStatusInOrderByDataHoraAberturaDesc(regulacao);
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
     * Atualiza a regulação médica (Médico Regulador no Web).
     */
    public Occurrence atualizarRegulacaoMedica(String id, RegulacaoMedica regulacao) {
        Occurrence occurrence = buscarPorId(id);
        occurrence.setRegulacaoMedica(regulacao);
        if (regulacao != null) {
            if (regulacao.isPrecisaAmbulancia()) {
                occurrence.setStatus(StatusOcorrencia.AGUARDANDO_DESPACHO);
            } else {
                occurrence.setStatus(StatusOcorrencia.FINALIZADA);
            }
        }
        return occurrenceRepository.save(occurrence);
    }

    /**
     * Registra o despacho de ambulância (Rádio Operador no Web).
     */
    public Occurrence despachar(String id, Despacho despacho) {
        Occurrence occurrence = buscarPorId(id);
        occurrence.setDespacho(despacho);
        occurrence.setStatus(StatusOcorrencia.EM_ATENDIMENTO);
        if (despacho != null && despacho.getAmbulanciaId() != null) {
            occurrence.setAmbulanceID(despacho.getAmbulanciaId());
        }
        return occurrenceRepository.save(occurrence);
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
        if (dto.inability() != null) {
            occurrence.setReportInability(dto.inability());
        }

        if (dto.victims() != null) {
            occurrence.setVictims(dto.victims());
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

            ambulance.setOccurrenceId(null);
            ambulance.setStatus(AmbulanceStatus.available);
            ambulanceRepository.save(ambulance);
        } else if (dto.status() == StatusOcorrencia.CANCELADA) {
            occurrence.setStatus(StatusOcorrencia.CANCELADA);
            occurrence.setOccurrenceType("CANCELLED");

            ambulance.setOccurrenceId(null);
            ambulance.setStatus(AmbulanceStatus.available);
            ambulanceRepository.save(ambulance);
        }

        return occurrenceRepository.save(occurrence);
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

        // 2. Se a ambulância está disponível, não possui ocorrência ativa em andamento
        if (ambulance.getStatus() == AmbulanceStatus.available) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Ambulância disponível, nenhuma ocorrência em andamento");
        }

        // 3. Extrai o occurrenceId vinculado à ambulância
        String occurrenceId = ambulance.getOccurrenceId();
        if (occurrenceId == null || occurrenceId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Nenhuma ocorrência atribuída a esta ambulância");
        }

        // 4. Busca a ocorrência pelo ID extraído
        return occurrenceRepository.findById(occurrenceId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ocorrência não encontrada"));
    }
}
