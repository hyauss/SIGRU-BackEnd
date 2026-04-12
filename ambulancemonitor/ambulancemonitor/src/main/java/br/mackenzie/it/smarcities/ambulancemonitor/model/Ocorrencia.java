package br.mackenzie.it.smarcities.ambulancemonitor.model;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import br.mackenzie.it.smarcities.ambulancemonitor.model.Enums.TipoOcorrencia;

@Document(collection = "ocorrencias")
public class Ocorrencia {
    
    @Id
    private String id;

    private LocalDateTime dataHora;
    private String descricao;
    private TipoOcorrencia tipo;

    private Localizacao localizacao;
    private Solicitante solicitanteId;

    private List<Victim> vitimas;

    
}
