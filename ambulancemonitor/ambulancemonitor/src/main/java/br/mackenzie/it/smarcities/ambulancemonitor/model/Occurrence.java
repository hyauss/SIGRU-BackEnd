package br.mackenzie.it.smarcities.ambulancemonitor.model;

import java.util.List;
import java.util.Map;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "ocorrencias")
public class Occurrence {
    
    @Id
    private String id;

    private String reportInability;
    private String ambulanceID;
    private List<Map<String, Object>> victims;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getReportInability() {
        return reportInability;
    }
    
    public void setReportInability(String reportInability) {
        this.reportInability = reportInability;
    }

    public String getAmbulanceID() {
        return ambulanceID;
    }

    public void setAmbulanceID(String ambulanceID) {
        this.ambulanceID = ambulanceID;
    }

    public List<Map<String, Object>> getVictims() {
        return victims;
    }

    public void setVictims(List<Map<String, Object>> victims) {
        this.victims = victims;
    }

    private String occurrenceType;
    private String timeOfOccurrence;
    private String address;
    private String emergencyMotive;
    private String emergencyNature;
    private String observations;
    private String conclusionType;
    private String hospital;
    private String hospitalLocation;

    public String getOccurrenceType() {
        return occurrenceType;
    }

    public void setOccurrenceType(String occurrenceType) {
        this.occurrenceType = occurrenceType;
    }

    public String getTimeOfOccurrence() {
        return timeOfOccurrence;
    }

    public void setTimeOfOccurrence(String timeOfOccurrence) {
        this.timeOfOccurrence = timeOfOccurrence;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Integer getNumberOfVictims() {
        return victims != null ? victims.size() : 0;
    }

    public String getEmergencyMotive() {
        return emergencyMotive;
    }

    public void setEmergencyMotive(String emergencyMotive) {
        this.emergencyMotive = emergencyMotive;
    }

    public String getEmergencyNature() {
        return emergencyNature;
    }

    public void setEmergencyNature(String emergencyNature) {
        this.emergencyNature = emergencyNature;
    }

    public String getObservations() {
        return observations;
    }

    public void setObservations(String observations) {
        this.observations = observations;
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
}
