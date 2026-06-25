package br.mackenzie.it.smarcities.ambulancemonitor.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import br.mackenzie.it.smarcities.ambulancemonitor.model.Enums.TipoUsuario;

@Document(collection = "usuarios")
public class Usuario {

    @Id
    private String id;

    private String nome;
    private TipoUsuario tipo;

    // getters e setters
}
