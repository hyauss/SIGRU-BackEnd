package br.mackenzie.it.smarcities.ambulancemonitor.dto;

import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import br.mackenzie.it.smarcities.ambulancemonitor.model.Cancelamento;
import br.mackenzie.it.smarcities.ambulancemonitor.model.Enums.StatusOcorrencia;

@JsonIgnoreProperties(ignoreUnknown = true)
public record OccurrenceDTO(
    String inability,
    List<Map<String, Object>> victims,
    String conclusionType,
    String hospital,
    String hospitalLocation,
    String occurrenceType,
    String address,
    String emergencyMotive,
    String emergencyNature,
    String observations,
    Cancelamento cancelamento,
    StatusOcorrencia status,
    Boolean triageCompleted,
    List<String> pacientesParaTransporte
) {}