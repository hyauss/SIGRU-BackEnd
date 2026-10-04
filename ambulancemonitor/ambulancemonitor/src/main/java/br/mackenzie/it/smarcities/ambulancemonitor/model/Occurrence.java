package br.mackenzie.it.smarcities.ambulancemonitor.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "ocorrencias")
public class Occurrence {
    
    @Id
    private String id;

    private String reportInability;
    private String ambulanceID;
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

    
}
