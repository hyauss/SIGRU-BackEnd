package br.mackenzie.it.smarcities.ambulancemonitor.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("Victims")
public class Victim {

    //Variaveis de Ambiente
    
    private String RG;
    private String nome;
    private int idade;
    private String sexo;
    private String tipoSanguineo;
    private int alarmeFrequenciaCardiaca;
    private int alarmePressaoArterial;
    private int alarmeFrequenciaRespiratoria;
    private int alarmeSaturacaoOxigenio;
    private int estado;
    private boolean consciente;
    private boolean respirando;
    private boolean sangramento;
    private boolean grave;
    @Id
    private String id;
    
    //Getters e Setters
    
    public String getRG() {
        return RG;
    }
    public void setRG(String rG) {
        RG = rG;
    }
    public int getAlarmeFrequenciaRespiratoria() {
        return alarmeFrequenciaRespiratoria;
    }
    public void setAlarmeFrequenciaRespiratoria(int alarmeFrequenciaRespiratoria) {
        this.alarmeFrequenciaRespiratoria = alarmeFrequenciaRespiratoria;
    }
    public String getId() {
        return id;
    }
    public void setId(String id) {
        this.id = id;
    }
    public String getNome() {
        return nome;
    }
    public void setNome(String nome) {
        this.nome = nome;
    }
    public int getIdade() {
        return idade;
    }
    public void setIdade(int idade) {
        this.idade = idade;
    }
    public String getSexo() {
        return sexo;
    }
    public void setSexo(String sexo) {
        this.sexo = sexo;
    }
    public String getTipoSanguineo() {
        return tipoSanguineo;
    }
    public void setTipoSanguineo(String tipoSanguineo) {
        this.tipoSanguineo = tipoSanguineo;
    }
    public int getAlarmeFrequenciaCardiaca() {
        return alarmeFrequenciaCardiaca;
    }
    public void setAlarmeFrequenciaCardiaca(int alarmeFrequenciaCardiaca) {
        this.alarmeFrequenciaCardiaca = alarmeFrequenciaCardiaca;
    }
    public int getAlarmePressaoArterial() {
        return alarmePressaoArterial;
    }
    public void setAlarmePressaoArterial(int alarmePressaoArterial) {
        this.alarmePressaoArterial = alarmePressaoArterial;
    }
    
    public void setFrequenciaRespiratoria(int alarmeFrequenciaRespiratoria) {
        this.alarmeFrequenciaRespiratoria = alarmeFrequenciaRespiratoria;
    }
    public int getAlarmeSaturacaoOxigenio() {
        return alarmeSaturacaoOxigenio;
    }
    public void setAlarmeSaturacaoOxigenio(int alarmeSaturacaoOxigenio) {
        this.alarmeSaturacaoOxigenio = alarmeSaturacaoOxigenio;
    }
    public int getEstado() {
        return estado;
    }
    public void setEstado(int estado) {
        this.estado = estado;
    }

    public boolean isConsciente() {
        return consciente;
    }
    public void setConsciente(boolean consciente) {
        this.consciente = consciente;
    }
    public boolean isRespirando() {
        return respirando;
    }
    public void setRespirando(boolean respirando) {
        this.respirando = respirando;
    }
    public boolean isSangramento() {
        return sangramento;
    }
    public void setSangramento(boolean sangramento) {
        this.sangramento = sangramento;
    }
    public boolean isGrave() {
        return grave;
    }
    public void setGrave(boolean grave) {
        this.grave = grave;
    }

     //Construtores

    public Victim(String rG, String nome, int idade, String sexo, String tipoSanguineo, int alarmeFrequenciaCardiaca,
            int alarmePressaoArterial, int alarmeFrequenciaRespiratoria, int alarmeSaturacaoOxigenio, int estado,
            boolean consciente, boolean respirando, boolean sangramento, boolean grave, String id) {
        RG = rG;
        this.nome = nome;
        this.idade = idade;
        this.sexo = sexo;
        this.tipoSanguineo = tipoSanguineo;
        this.alarmeFrequenciaCardiaca = alarmeFrequenciaCardiaca;
        this.alarmePressaoArterial = alarmePressaoArterial;
        this.alarmeFrequenciaRespiratoria = alarmeFrequenciaRespiratoria;
        this.alarmeSaturacaoOxigenio = alarmeSaturacaoOxigenio;
        this.estado = estado;
        this.consciente = consciente;
        this.respirando = respirando;
        this.sangramento = sangramento;
        this.grave = grave;
        this.id = id;
    }

    public Victim(){
        RG=null;
        nome=null;
        idade=-99;
        sexo=null;
        tipoSanguineo=null;
        alarmeFrequenciaCardiaca=-99;
        alarmePressaoArterial=-99;
        alarmeFrequenciaRespiratoria=-99;
        alarmeSaturacaoOxigenio=-99;
        estado=-99;
        consciente = false;
        respirando = false;
        sangramento = false;
        grave = false;
    }
}
