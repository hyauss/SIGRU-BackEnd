package br.mackenzie.it.smarcities.ambulancemonitor.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("Socorristas")
public class Socorrista {

    // Variaveis de Ambiente

    @Id
    public String id;
    private int unidade;
    @Indexed(unique = true)
    private String rg;
    // Getters e Setters

    public int getUnidade() {
        return unidade;
    }

    public void setUnidade(int unidade) {
        this.unidade = unidade;
    }
    
    public String getRg() {
        return rg;
    }

    public void setRg(String rG) {
        rg = rG;
    }

    // Constutores

    public Socorrista(String rG, int unidade) {
        rg = rG;
        this.unidade = unidade;
    }

    public Socorrista() {
        rg = null;
        this.unidade = 0;
    }

}