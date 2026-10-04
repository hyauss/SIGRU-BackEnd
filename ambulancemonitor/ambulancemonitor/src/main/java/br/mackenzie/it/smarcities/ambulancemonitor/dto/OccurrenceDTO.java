package br.mackenzie.it.smarcities.ambulancemonitor.dto;

import java.util.List;
import java.util.Map;

public record OccurrenceDTO(
    String inability,
    List<Map<String, Object>> victims
) {}