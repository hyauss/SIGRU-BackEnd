package br.mackenzie.it.smarcities.ambulancemonitor.dto;

import jakarta.validation.constraints.Size;

public record LoginCRUDTO(
    @Size(max = 100)
    String email,
    @Size(min = 4, max = 100)
    String senha
) {}
