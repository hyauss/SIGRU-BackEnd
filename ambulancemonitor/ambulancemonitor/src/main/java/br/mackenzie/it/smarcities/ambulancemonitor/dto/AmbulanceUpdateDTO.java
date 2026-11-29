package br.mackenzie.it.smarcities.ambulancemonitor.dto;

import br.mackenzie.it.smarcities.ambulancemonitor.model.Enums.AmbulanceStatus;

public record AmbulanceUpdateDTO(
    AmbulanceStatus status,
    String occurrenceId
) {}