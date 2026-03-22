package br.mackenzie.it.smarcities.ambulancemonitor.model;

import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import br.mackenzie.it.smarcities.ambulancemonitor.model.Enums.StatusOcorrencia;

@Document(collection = "atendimentos")
public class Atendimento {

    @Id
    private String id;

    @Indexed
    private String ocorrenciaId;

    private StatusOcorrencia status;

    private LocalDateTime inicio;
    private LocalDateTime fim;
    private String tarmId;
    private RegulacaoMedica regulacaoMedica;
    private Despacho despacho;

    // getters e setters
}