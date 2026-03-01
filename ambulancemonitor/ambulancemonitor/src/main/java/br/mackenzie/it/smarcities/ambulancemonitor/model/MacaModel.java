package br.mackenzie.it.smarcities.ambulancemonitor.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("MacaModel")
public class MacaModel {
    @Id
    private String id;
    private int rssi;
    
    public String getId() {
        return id;
    }
    public void setId(String id) {
        this.id = id;
    }
    public int getRssi() {
        return rssi;
    }
    public void setRssi(int rssi) {
        this.rssi = rssi;
    }
    public MacaModel(String id, int rssi) {
        this.id = id;
        this.rssi = rssi;
    }

    public MacaModel() {
    }
}
