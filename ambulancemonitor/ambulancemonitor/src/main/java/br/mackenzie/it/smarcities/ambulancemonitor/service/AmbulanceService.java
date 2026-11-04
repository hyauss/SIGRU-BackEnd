package br.mackenzie.it.smarcities.ambulancemonitor.service;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Scanner;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.fasterxml.jackson.databind.ObjectMapper;

import br.mackenzie.it.smarcities.ambulancemonitor.dto.AmbulanceUpdateDTO;
import br.mackenzie.it.smarcities.ambulancemonitor.model.Ambulance;
import br.mackenzie.it.smarcities.ambulancemonitor.model.Occurrence;
import br.mackenzie.it.smarcities.ambulancemonitor.model.Socorrista;
import br.mackenzie.it.smarcities.ambulancemonitor.model.Enums.AmbulanceStatus;
import br.mackenzie.it.smarcities.ambulancemonitor.model.Enums.StatusOcorrencia;
import br.mackenzie.it.smarcities.ambulancemonitor.model.execoesEspecificas.cpfInvalidoException;
import br.mackenzie.it.smarcities.ambulancemonitor.repository.AmbulanceRepository;
import br.mackenzie.it.smarcities.ambulancemonitor.repository.OccurrenceRepository;
import br.mackenzie.it.smarcities.ambulancemonitor.repository.SocorristaRepository;
import br.mackenzie.it.smarcities.ambulancemonitor.repository.VictimRepository;
import br.mackenzie.it.smarcities.ambulancemonitor.websocket.CruWebSocketHandler;

@Service
public class AmbulanceService {
    Scanner input = new Scanner(System.in);

    @Autowired
    private VictimService victimService;

    @Autowired
    private SocorristaService socorristaService;

    @Autowired
    private AmbulanceRepository ambulanceRepository;

    @Autowired
    private OccurrenceRepository occurrenceRepository;

    @Autowired
    private SocorristaRepository socorristaRepository;

    @Autowired
    private VictimRepository victimRepository;

    @Autowired
    private CruWebSocketHandler cruWebSocketHandler;

    public AmbulanceService() {
    }

    // Isso é um add no BD
    public Ambulance save(Ambulance ambulance) {
        Socorrista socorrista = socorristaService.getSocorristaByCPF(ambulance.getCpfSocorrista());
        if (socorrista != null) {
            return ambulanceRepository.save(ambulance);
        } else {
            System.out.print("entrou na exe");
            throw new cpfInvalidoException("O CPF: " + ambulance.getCpfSocorrista() + " não foi encontrado.");
        }
    }

    public Ambulance getAmbulanceByPlaca(String placa) {
        Ambulance ambulance = ambulanceRepository.findByplaca(placa);
        if (ambulance != null) {
            return ambulance;
        }
        return null;
    }

    public Ambulance getAmbulanceById(String id) {
        Ambulance ambulance = ambulanceRepository.findByid(id);
        if (ambulance != null) {
            return ambulance;
        }
        return null;
    }

    public List getAllAmbulances() {
        return this.ambulanceRepository.findAll();
    }

    public boolean hasEmergency(String placa) {
        if (emergencyPriority(placa) == 1) {
            return true;
        }
        return false;
    }

    public int emergencyPriority(String placa) {
        Ambulance ambulance = ambulanceRepository.findByplaca(placa);
        if (ambulance == null) {
            return -89;
        }
        int alarmes = victimService.verifyConditions(placa);
        if (alarmes >= 1) {
            ambulance.setSituacaoEmergencia(1);
            return ambulance.getSituacaoEmergencia();
        } else {
            ambulance.setSituacaoEmergencia(0);
            return ambulance.getSituacaoEmergencia();
        }
    }

    // Recebe lat e long de um ponto e devolve baseado na posição da ambulancia a
    // distância.

    public double howFar(String placa, double latLocal, double longLocal) {
        Ambulance ambulance = ambulanceRepository.findByplaca(placa);
        if (ambulance == null) {
            return -89;
        }
        double raioTerra = 6371.01;
        double latAmbulance = Math.toRadians(ambulance.getLatitude());
        double longAmbulance = Math.toRadians(ambulance.getLongitude());
        latLocal = Math.toRadians(latLocal);
        longLocal = Math.toRadians(longLocal);
        double deltaLat = latLocal - latAmbulance;
        double deltaLon = longLocal - longAmbulance;
        double a = Math.pow(Math.sin(deltaLat / 2), 2)
                + Math.cos(latAmbulance) * Math.cos(latLocal) * Math.pow(Math.sin(deltaLon / 2), 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return raioTerra * c;
    }

    public Boolean isReady(String placa) {
        Ambulance ambulance = ambulanceRepository.findByplaca(placa);
        if (ambulance != null) {
            // Estudar melhor o hardware
            return true;
        }
        return false;
    }

    public boolean openToCall(String placa) {
        if (hasEmergency(placa) == true || isReady(placa) == false) {
            return false;
        }
        return true;
    }

    public Ambulance patch(String placa, AmbulanceUpdateDTO dto) {
        Ambulance ambulance = ambulanceRepository.findByplaca(placa);

        if (ambulance == null) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Ambulância não encontrada"
            );
        }

        AmbulanceStatus statusAnterior = ambulance.getStatus();

        String occurrenceId = ambulance.getOccurrenceId();

        if (dto.occurrenceId() != null && !dto.occurrenceId().isBlank()) {
            occurrenceId = dto.occurrenceId();
            ambulance.setOccurrenceId(occurrenceId);
        }

        if (dto.status() != null) {
            AmbulanceStatus novoStatus = dto.status();

            // Não permite indisponibilizar uma ambulância em atendimento.
            if (novoStatus == AmbulanceStatus.notAvailable
                    && statusAnterior != AmbulanceStatus.available
                    && statusAnterior != AmbulanceStatus.notAvailable) {
                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Não é possível indisponibilizar uma ambulância em atendimento."
                );
            }
            
            ambulance.setStatus(novoStatus);

            // Sincroniza o status da ocorrência vinculada, se houver.
            if (occurrenceId != null && !occurrenceId.isBlank()) {
                Occurrence occurrence = occurrenceRepository
                    .findById(occurrenceId)
                    .orElse(null);

                if (occurrence != null) {
                    sincronizarStatusOcorrencia(occurrence, novoStatus);
                    occurrenceRepository.save(occurrence);
                }
            }

            if (novoStatus == AmbulanceStatus.available) {
                ambulance.setOccurrenceId(null);
            }

        } else if (dto.occurrenceId() != null
                && dto.occurrenceId().isBlank()) {
            ambulance.setOccurrenceId(null);
        }

        Ambulance salva = ambulanceRepository.save(ambulance);

        // Notificação existente: ambulância aguardando liberação do RO.
        if (dto.status() == AmbulanceStatus.awaitingRadioOperator
                && occurrenceId != null
                && !occurrenceId.isBlank()) {

            try {
                Map<String, Object> mensagem = new LinkedHashMap<>();

                mensagem.put("tipo", "AGUARDANDO_LIBERACAO_RO");
                mensagem.put("ocorrenciaId", occurrenceId);
                mensagem.put("placaAmbulancia", salva.getPlaca());
                mensagem.put("statusAmbulancia", salva.getStatus().name());

                cruWebSocketHandler.notificarAguardandoLiberacaoRo(
                    new ObjectMapper().writeValueAsString(mensagem)
                );

            } catch (Exception e) {
                System.err.println(
                    "[WS CRU] Erro ao notificar RO: " + e.getMessage()
                );
            }
        }

        // Atualização automática do painel do RO.
        if (dto.status() != null && statusAnterior != salva.getStatus()) {

            try {
                Map<String, Object> mensagem = new LinkedHashMap<>();
                mensagem.put("tipo", "ATUALIZAR_PAINEL_RO");

                cruWebSocketHandler.notificarAtualizacaoPainelRo(
                    new ObjectMapper().writeValueAsString(mensagem)
                );

                System.out.println(
                    "[WS CRU] Atualização do painel RO solicitada."
                );

            } catch (Exception e) {
                System.err.println(
                    "[WS CRU] Erro ao solicitar atualização do painel RO: "
                        + e.getMessage()
                );
            }
        }

        return salva;
    }

    private void sincronizarStatusOcorrencia(Occurrence occurrence, AmbulanceStatus ambulanceStatus) {
        List<StatusOcorrencia> statusEncerrados = List.of(
            StatusOcorrencia.FINALIZADA,
            StatusOcorrencia.CANCELADA,
            StatusOcorrencia.DESISTENCIA,
            StatusOcorrencia.MR_ORIENTOU
        );

        // Se a ocorrência já foi finalizada ou cancelada, não alteramos para status ativo
        if (statusEncerrados.contains(occurrence.getStatus()) && ambulanceStatus != AmbulanceStatus.available) {
            return;
        }

        switch (ambulanceStatus) {
            case inRoute:
            case triage:
            case awaitingMedicalReguladtor:
            case localTreatment:
                occurrence.setStatus(StatusOcorrencia.EM_ATENDIMENTO);
                occurrence.setOccurrenceType("ONGOING");
                break;

            case inHospitalRoute:
                occurrence.setStatus(StatusOcorrencia.EM_TRANSPORTE);
                occurrence.setOccurrenceType("ONGOING");
                break;

            case awaitinHospitalBed:
            case caseHandover:
                occurrence.setStatus(StatusOcorrencia.NO_HOSPITAL);
                occurrence.setOccurrenceType("ONGOING");
                break;

            case awaitingRadioOperator:
                // A equipe concluiu o atendimento e aguarda liberação do RO.
                // A ocorrência permanece ativa.
                occurrence.setStatus(StatusOcorrencia.EM_ATENDIMENTO);
                occurrence.setOccurrenceType("ONGOING");
                break;

            case replenishingMaterials:
                // O reabastecimento não finaliza a ocorrência.
                // A transição para AGUARDANDO_FINALIZACAO será feita pelo RO.
                break;

            case available:
                if (!statusEncerrados.contains(occurrence.getStatus())) {
                    occurrence.setStatus(StatusOcorrencia.FINALIZADA);
                    occurrence.setOccurrenceType("COMPLETED");
                    if (occurrence.getDataHoraFechamento() == null) {
                        occurrence.setDataHoraFechamento(LocalDateTime.now());
                    }
                }
                break;

            case notAvailable:
                break;
        }
    }
}