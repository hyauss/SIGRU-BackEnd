package br.mackenzie.it.smarcities.ambulancemonitor.model;

import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;

public class RegulacaoMedica {
   
    @Id
    private String id;

    private String medicoId;
    private LocalDateTime inicio;
    private String classificacaoRisco; // VERMELHO, AMARELO, VERDE, etc.
    private String justificativaClinica;
    private boolean precisaAmbulancia;
    private String tipoAmbulancia; // USA, USB
    private String orientacoes;

    public RegulacaoMedica() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getMedicoId() {
        return medicoId;
    }

    public void setMedicoId(String medicoId) {
        this.medicoId = medicoId;
    }

    public LocalDateTime getInicio() {
        return inicio;
    }

    public void setInicio(LocalDateTime inicio) {
        this.inicio = inicio;
    }

    public String getClassificacaoRisco() {
        return classificacaoRisco;
    }

    public void setClassificacaoRisco(String classificacaoRisco) {
        this.classificacaoRisco = classificacaoRisco;
    }

    public String getJustificativaClinica() {
        return justificativaClinica;
    }

    public void setJustificativaClinica(String justificativaClinica) {
        this.justificativaClinica = justificativaClinica;
    }

    public boolean isPrecisaAmbulancia() {
        return precisaAmbulancia;
    }

    public void setPrecisaAmbulancia(boolean precisaAmbulancia) {
        this.precisaAmbulancia = precisaAmbulancia;
    }

    public String getTipoAmbulancia() {
        return tipoAmbulancia;
    }

    public void setTipoAmbulancia(String tipoAmbulancia) {
        this.tipoAmbulancia = tipoAmbulancia;
    }

    public String getOrientacoes() {
        return orientacoes;
    }

    public void setOrientacoes(String orientacoes) {
        this.orientacoes = orientacoes;
    }
}