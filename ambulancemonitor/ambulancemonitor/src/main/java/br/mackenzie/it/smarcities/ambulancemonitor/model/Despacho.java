package br.mackenzie.it.smarcities.ambulancemonitor.model;

import java.time.LocalDateTime;

public class Despacho {

    private String radioOperadorId;
    private String ambulanciaId;
    private String hospitalId;

    private LocalDateTime horarioDespacho;
    private LocalDateTime chegadaLocal;
    private LocalDateTime saidaLocal;
    private LocalDateTime chegadaHospital;

    public Despacho() {
    }

    public String getRadioOperadorId() {
        return radioOperadorId;
    }

    public void setRadioOperadorId(String radioOperadorId) {
        this.radioOperadorId = radioOperadorId;
    }

    public String getAmbulanciaId() {
        return ambulanciaId;
    }

    public void setAmbulanciaId(String ambulanciaId) {
        this.ambulanciaId = ambulanciaId;
    }

    public String getHospitalId() {
        return hospitalId;
    }

    public void setHospitalId(String hospitalId) {
        this.hospitalId = hospitalId;
    }

    public LocalDateTime getHorarioDespacho() {
        return horarioDespacho;
    }

    public void setHorarioDespacho(LocalDateTime horarioDespacho) {
        this.horarioDespacho = horarioDespacho;
    }

    public LocalDateTime getChegadaLocal() {
        return chegadaLocal;
    }

    public void setChegadaLocal(LocalDateTime chegadaLocal) {
        this.chegadaLocal = chegadaLocal;
    }

    public LocalDateTime getSaidaLocal() {
        return saidaLocal;
    }

    public void setSaidaLocal(LocalDateTime saidaLocal) {
        this.saidaLocal = saidaLocal;
    }

    public LocalDateTime getChegadaHospital() {
        return chegadaHospital;
    }

    public void setChegadaHospital(LocalDateTime chegadaHospital) {
        this.chegadaHospital = chegadaHospital;
    }
}
