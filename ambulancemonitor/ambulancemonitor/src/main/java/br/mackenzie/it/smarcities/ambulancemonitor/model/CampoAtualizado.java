package br.mackenzie.it.smarcities.ambulancemonitor.model;

public class CampoAtualizado {
    private String campo;
    private String valor;

    public CampoAtualizado() {
    }

    public CampoAtualizado(String campo, String valor) {
        this.campo = campo;
        this.valor = valor;
    }

    public String getCampo() {
        return campo;
    }

    public void setCampo(String campo) {
        this.campo = campo;
    }

    public String getValor() {
        return valor;
    }

    public void setValor(String valor) {
        this.valor = valor;
    }
}
