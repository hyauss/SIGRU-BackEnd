package br.mackenzie.it.smarcities.ambulancemonitor.model;

import org.springframework.data.annotation.Id;

public class Solicitante {
    @Id
    public String id;
    private String nome;
    private String telefone;
}
