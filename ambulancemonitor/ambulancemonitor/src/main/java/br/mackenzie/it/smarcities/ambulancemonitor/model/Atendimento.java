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

    public Atendimento() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getOcorrenciaId() {
        return ocorrenciaId;
    }

    public void setOcorrenciaId(String ocorrenciaId) {
        this.ocorrenciaId = ocorrenciaId;
    }

    public String getRegulacaoMedicaId() {
        return regulacaoMedicaId;
    }

    public void setRegulacaoMedicaId(String regulacaoMedicaId) {
        this.regulacaoMedicaId = regulacaoMedicaId;
    }

    public String getTarmId() {
        return tarmId;
    }

    public void setTarmId(String tarmId) {
        this.tarmId = tarmId;
    }

    public String getDespachoId() {
        return despachoId;
    }

    public void setDespachoId(String despachoId) {
        this.despachoId = despachoId;
    }

    public StatusOcorrencia getStatus() {
        return status;
    }

    public void setStatus(StatusOcorrencia status) {
        this.status = status;
    }

    public LocalDateTime getInicio() {
        return inicio;
    }

    public void setInicio(LocalDateTime inicio) {
        this.inicio = inicio;
    }

    public LocalDateTime getFim() {
        return fim;
    }

    public void setFim(LocalDateTime fim) {
        this.fim = fim;
    }
}