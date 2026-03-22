package br.mackenzie.it.smarcities.ambulancemonitor.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "hospitais")
public class Hospital {

    @Id
    private String id;

    private String nome;
    private int capacidade;
    private int vagasDisponiveis;

    // getters e setters
}
