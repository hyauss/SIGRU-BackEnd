package br.mackenzie.it.smarcities.ambulancemonitor.model;

import java.time.LocalDateTime;
import java.util.List;

public class AtualizacaoOcorrencia {

    private String origem;
    private LocalDateTime dataHora;
    private List<CampoAtualizado> campos;

    public AtualizacaoOcorrencia() {
    }

    public AtualizacaoOcorrencia(String origem, LocalDateTime dataHora, List<CampoAtualizado> campos) {
        this.origem = origem;
        this.dataHora = dataHora;
        this.campos = campos;
    }

    public String getOrigem() {
        return origem;
    }

    public void setOrigem(String origem) {
        this.origem = origem;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public void setDataHora(LocalDateTime dataHora) {
        this.dataHora = dataHora;
    }

    public List<CampoAtualizado> getCampos() {
        return campos;
    }

    public void setCampos(List<CampoAtualizado> campos) {
        this.campos = campos;
    }
}