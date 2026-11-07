package br.mackenzie.it.smarcities.ambulancemonitor.model;

import java.util.HashMap;
import java.util.Map;

public class TriagemTarm {

    private String apelido;
    private String descricaoOcorrencia;
    private String tarmId;

    // 3S Detectado
    private boolean forteValenciaSocial;
    private boolean etiologiaPotencialmenteGrave;
    private boolean semiologiaPotencialmenteGrave;

    // Dados Preliminares do Paciente
    private String falaDoPaciente;
    private String consegueFalar;
    private String mexeOsBracos;
    private String mexeAsPernas;
    private String respiracaoPaciente;
    private String estaComFaltaDeAr;
    private String corPeleNormal;
    private String peleQuenteOuFria;
    private String estaSangrando;
    private String quantoOndeSangrando;
    private String queixasAdicionais;
    private Integer quantidadeVitimas;

    // Perguntas e respostas dinâmicas específicas do protocolo (RC1, RC2, RT1...)
    private Map<String, Object> respostasEspecificas = new HashMap<>();

    public TriagemTarm() {
    }

    public String getApelido() {
        return apelido;
    }

    public void setApelido(String apelido) {
        this.apelido = apelido;
    }

    public String getDescricaoOcorrencia() {
        return descricaoOcorrencia;
    }

    public void setDescricaoOcorrencia(String descricaoOcorrencia) {
        this.descricaoOcorrencia = descricaoOcorrencia;
    }

    public boolean isForteValenciaSocial() {
        return forteValenciaSocial;
    }

    public void setForteValenciaSocial(boolean forteValenciaSocial) {
        this.forteValenciaSocial = forteValenciaSocial;
    }

    public boolean isEtiologiaPotencialmenteGrave() {
        return etiologiaPotencialmenteGrave;
    }

    public void setEtiologiaPotencialmenteGrave(boolean etiologiaPotencialmenteGrave) {
        this.etiologiaPotencialmenteGrave = etiologiaPotencialmenteGrave;
    }

    public boolean isSemiologiaPotencialmenteGrave() {
        return semiologiaPotencialmenteGrave;
    }

    public void setSemiologiaPotencialmenteGrave(boolean semiologiaPotencialmenteGrave) {
        this.semiologiaPotencialmenteGrave = semiologiaPotencialmenteGrave;
    }

    public String getFalaDoPaciente() {
        return falaDoPaciente;
    }

    public void setFalaDoPaciente(String falaDoPaciente) {
        this.falaDoPaciente = falaDoPaciente;
    }

    public String getConsegueFalar() {
        return consegueFalar;
    }

    public void setConsegueFalar(String consegueFalar) {
        this.consegueFalar = consegueFalar;
    }

    public String getMexeOsBracos() {
        return mexeOsBracos;
    }

    public void setMexeOsBracos(String mexeOsBracos) {
        this.mexeOsBracos = mexeOsBracos;
    }

    public String getMexeAsPernas() {
        return mexeAsPernas;
    }

    public void setMexeAsPernas(String mexeAsPernas) {
        this.mexeAsPernas = mexeAsPernas;
    }

    public String getRespiracaoPaciente() {
        return respiracaoPaciente;
    }

    public void setRespiracaoPaciente(String respiracaoPaciente) {
        this.respiracaoPaciente = respiracaoPaciente;
    }

    public String getEstaComFaltaDeAr() {
        return estaComFaltaDeAr;
    }

    public void setEstaComFaltaDeAr(String estaComFaltaDeAr) {
        this.estaComFaltaDeAr = estaComFaltaDeAr;
    }

    public String getCorPeleNormal() {
        return corPeleNormal;
    }

    public void setCorPeleNormal(String corPeleNormal) {
        this.corPeleNormal = corPeleNormal;
    }

    public String getPeleQuenteOuFria() {
        return peleQuenteOuFria;
    }

    public void setPeleQuenteOuFria(String peleQuenteOuFria) {
        this.peleQuenteOuFria = peleQuenteOuFria;
    }

    public String getEstaSangrando() {
        return estaSangrando;
    }

    public void setEstaSangrando(String estaSangrando) {
        this.estaSangrando = estaSangrando;
    }

    public String getQuantoOndeSangrando() {
        return quantoOndeSangrando;
    }

    public void setQuantoOndeSangrando(String quantoOndeSangrando) {
        this.quantoOndeSangrando = quantoOndeSangrando;
    }

    public String getQueixasAdicionais() {
        return queixasAdicionais;
    }

    public void setQueixasAdicionais(String queixasAdicionais) {
        this.queixasAdicionais = queixasAdicionais;
    }

    public Integer getQuantidadeVitimas() {
        return quantidadeVitimas;
    }

    public void setQuantidadeVitimas(Integer quantidadeVitimas) {
        this.quantidadeVitimas = quantidadeVitimas;
    }

    public Map<String, Object> getRespostasEspecificas() {
        return respostasEspecificas;
    }

    public void setRespostasEspecificas(Map<String, Object> respostasEspecificas) {
        this.respostasEspecificas = respostasEspecificas;
    }

    public String getTarmId() {
        return tarmId;
    }

    public void setTarmId(String tarmId) {
        this.tarmId = tarmId;
    }
}
