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

    @Indexed
    private String regulacaoMedicaId;
    
    @Indexed
    private String tarmId;
    
    @Indexed
    private String despachoId;

    private StatusOcorrencia status;
    private LocalDateTime inicio;
    private LocalDateTime fim;
    

    // getters e setters
}