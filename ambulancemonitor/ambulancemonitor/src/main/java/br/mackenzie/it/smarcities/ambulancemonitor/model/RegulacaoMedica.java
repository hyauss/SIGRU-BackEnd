package br.mackenzie.it.smarcities.ambulancemonitor.model;

import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;

public class RegulacaoMedica {
   
    @Id
    private String id;

    private String medicoId;
    private LocalDateTime inicio;
    private String classificacaoRisco;
    private String justificativaClinica;
    private boolean precisaAmbulancia;
    private String tipoAmbulancia;
    private String orientacoes;

    // getters e setters
}