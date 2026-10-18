package br.mackenzie.it.smarcities.ambulancemonitor.model;

import java.time.LocalDateTime;

public class RiscoRelatado {

    private LocalDateTime dataHoraRelato;
    private String orgaoAcionado;
    private String retornoOrgao;
    private LocalDateTime dataHoraEncerramento;

    public LocalDateTime getDataHoraRelato() {
        return dataHoraRelato;
    }

    public void setDataHoraRelato(LocalDateTime dataHoraRelato) {
        this.dataHoraRelato = dataHoraRelato;
    }

    public String getOrgaoAcionado() {
        return orgaoAcionado;
    }

    public void setOrgaoAcionado(String orgaoAcionado) {
        this.orgaoAcionado = orgaoAcionado;
    }

    public String getRetornoOrgao() {
        return retornoOrgao;
    }

    public void setRetornoOrgao(String retornoOrgao) {
        this.retornoOrgao = retornoOrgao;
    }

    public LocalDateTime getDataHoraEncerramento() {
        return dataHoraEncerramento;
    }

    public void setDataHoraEncerramento(LocalDateTime dataHoraEncerramento) {
        this.dataHoraEncerramento = dataHoraEncerramento;
    }
}