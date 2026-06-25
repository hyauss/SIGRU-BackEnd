package br.mackenzie.it.smarcities.ambulancemonitor.model;

import java.time.LocalDateTime;

public class Despacho {

    private String radioOperadorId;

    private String ambulanciaId;
    private String hospitalId;

    private LocalDateTime horarioDespacho;
    private LocalDateTime chegadaLocal;
    private LocalDateTime saidaLocal;
    private LocalDateTime chegadaHospital;

    // getters e setters
}
