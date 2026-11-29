package br.mackenzie.it.smarcities.ambulancemonitor.model;

public class Localizacao {

    private String logradouro;
    private String endereco;
    private String numero;
    private String bairro;
    private String municipio;
    private String cidade;
    private String avenidaProxima;
    private String referenciaAvenida;
    private String referenciaLocal;
    private String referencia;

    public Localizacao() {
    }

    public Localizacao(String logradouro, String numero, String bairro, String municipio) {
        this.logradouro = logradouro;
        this.endereco = logradouro;
        this.numero = numero;
        this.bairro = bairro;
        this.municipio = municipio;
        this.cidade = municipio;
    }

    public String formatarEnderecoCompleto() {
        StringBuilder sb = new StringBuilder();
        String rua = (logradouro != null && !logradouro.isBlank()) ? logradouro : endereco;
        if (rua != null && !rua.isBlank()) {
            sb.append(rua);
        }
        if (numero != null && !numero.isBlank()) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(numero);
        }
        if (bairro != null && !bairro.isBlank()) {
            if (sb.length() > 0) sb.append(" - ");
            sb.append(bairro);
        }
        String cid = (municipio != null && !municipio.isBlank()) ? municipio : cidade;
        if (cid != null && !cid.isBlank()) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(cid);
        }
        String ref = (referenciaLocal != null && !referenciaLocal.isBlank()) ? referenciaLocal : referencia;
        if (ref != null && !ref.isBlank()) {
            if (sb.length() > 0) sb.append(" (Ref: ").append(ref).append(")");
        }
        return sb.toString();
    }

    public String getLogradouro() {
        return logradouro != null ? logradouro : endereco;
    }

    public void setLogradouro(String logradouro) {
        this.logradouro = logradouro;
        if (this.endereco == null) {
            this.endereco = logradouro;
        }
    }

    public String getEndereco() {
        return endereco != null ? endereco : logradouro;
    }

    public void setEndereco(String endereco) {
        this.endereco = endereco;
        if (this.logradouro == null) {
            this.logradouro = endereco;
        }
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public String getBairro() {
        return bairro;
    }

    public void setBairro(String bairro) {
        this.bairro = bairro;
    }

    public String getMunicipio() {
        return municipio != null ? municipio : cidade;
    }

    public void setMunicipio(String municipio) {
        this.municipio = municipio;
        if (this.cidade == null) {
            this.cidade = municipio;
        }
    }

    public String getCidade() {
        return cidade != null ? cidade : municipio;
    }

    public void setCidade(String cidade) {
        this.cidade = cidade;
        if (this.municipio == null) {
            this.municipio = cidade;
        }
    }

    public String getAvenidaProxima() {
        return avenidaProxima;
    }

    public void setAvenidaProxima(String avenidaProxima) {
        this.avenidaProxima = avenidaProxima;
    }

    public String getReferenciaAvenida() {
        return referenciaAvenida;
    }

    public void setReferenciaAvenida(String referenciaAvenida) {
        this.referenciaAvenida = referenciaAvenida;
    }

    public String getReferenciaLocal() {
        return referenciaLocal != null ? referenciaLocal : referencia;
    }

    public void setReferenciaLocal(String referenciaLocal) {
        this.referenciaLocal = referenciaLocal;
        if (this.referencia == null) {
            this.referencia = referenciaLocal;
        }
    }

    public String getReferencia() {
        return referencia != null ? referencia : referenciaLocal;
    }

    public void setReferencia(String referencia) {
        this.referencia = referencia;
        if (this.referenciaLocal == null) {
            this.referenciaLocal = referencia;
        }
    }
}
