package br.mackenzie.it.smarcities.ambulancemonitor.dto;

import jakarta.validation.constraints.Size;

public record LoginDTO(
    @Size(max = 100)
    String CPF,
    @Size(min = 4, max = 100)
    String senha,
    @Size(min = 7, max = 8)
    String placa
) {}
