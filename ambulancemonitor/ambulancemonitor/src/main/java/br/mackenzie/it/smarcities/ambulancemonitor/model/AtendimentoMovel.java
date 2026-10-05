package br.mackenzie.it.smarcities.ambulancemonitor.model;

import java.util.List;
import java.util.Map;

public class AtendimentoMovel {

    private String ambulanceId;
    private String reportInability;
    private List<Map<String, Object>> victims;
    private String conclusionType;
    private String hospital;
    private String hospitalLocation;
    private String observations;

    public AtendimentoMovel() {
    }

    public AtendimentoMovel(String ambulanceId, String reportInability, List<Map<String, Object>> victims,
                            String conclusionType, String hospital, String hospitalLocation, String observations) {
        this.ambulanceId = ambulanceId;
        this.reportInability = reportInability;
        this.victims = victims;
        this.conclusionType = conclusionType;
        this.hospital = hospital;
        this.hospitalLocation = hospitalLocation;
        this.observations = observations;
    }

    public String getAmbulanceId() {
        return ambulanceId;
    }

    public void setAmbulanceId(String ambulanceId) {
        this.ambulanceId = ambulanceId;
    }

    public String getReportInability() {
        return reportInability;
    }

    public void setReportInability(String reportInability) {
        this.reportInability = reportInability;
    }

    public List<Map<String, Object>> getVictims() {
        return victims;
    }

    public void setVictims(List<Map<String, Object>> victims) {
        this.victims = victims;
    }

    public String getConclusionType() {
        return conclusionType;
    }

    public void setConclusionType(String conclusionType) {
        this.conclusionType = conclusionType;
    }

    public String getHospital() {
        return hospital;
    }

    public void setHospital(String hospital) {
        this.hospital = hospital;
    }

    public String getHospitalLocation() {
        return hospitalLocation;
    }

    public void setHospitalLocation(String hospitalLocation) {
        this.hospitalLocation = hospitalLocation;
    }

    public String getObservations() {
        return observations;
    }

    public void setObservations(String observations) {
        this.observations = observations;
    }
}
