package br.mackenzie.it.smarcities.ambulancemonitor.dto;

import java.util.List;
import java.util.Map;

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
    String observations
) {}