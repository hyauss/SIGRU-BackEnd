package br.mackenzie.it.smarcities.ambulancemonitor.dto;

import java.util.Map;

import br.mackenzie.it.smarcities.ambulancemonitor.model.Cancelamento;
import br.mackenzie.it.smarcities.ambulancemonitor.model.Localizacao;
import br.mackenzie.it.smarcities.ambulancemonitor.model.Solicitante;
import br.mackenzie.it.smarcities.ambulancemonitor.model.TriagemTarm;

public class NovaOcorrenciaTarmDTO {
    private String id;

    // Estrutura modular/aninhada
    private String tipoLigacao;
    private Solicitante solicitante;
    private Localizacao localizacao;
    private TriagemTarm triagemTarm;

    // Campo para verificar se é cancelamento
    private Cancelamento cancelamento;

    // Campos planos opcionais (para aceitar tanto JSON aninhado quanto plano do front-end)
    private String nomeSolicitante;
    private String telefoneSolicitante;
    private String municipio;
    private String cidade;
    private String bairro;
    private String logradouro;
    private String endereco;
    private String numero;
    private String avenidaProxima;
    private String referenciaAvenida;
    private String referenciaLocal;
    private String referencia;

    private String apelido;
    private String descricaoOcorrencia;
    private Boolean forteValenciaSocial;
    private Boolean etiologiaPotencialmenteGrave;
    private Boolean semiologiaPotencialmenteGrave;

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
    private Map<String, Object> respostasEspecificas;

    private String ocorrenciaAssociadaId;

    private String motivoDesistencia;

    public NovaOcorrenciaTarmDTO() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTipoLigacao() {
        return tipoLigacao;
    }

    public void setTipoLigacao(String tipoLigacao) {
        this.tipoLigacao = tipoLigacao;
    }

    public Solicitante getSolicitante() {
        if (solicitante != null) {
            return solicitante;
        }
        if (nomeSolicitante != null || telefoneSolicitante != null) {
            return new Solicitante(nomeSolicitante, telefoneSolicitante);
        }
        return null;
    }

    public void setSolicitante(Solicitante solicitante) {
        this.solicitante = solicitante;
    }

    public Localizacao getLocalizacao() {
        if (localizacao != null) {
            return localizacao;
        }
        String rua = logradouro != null ? logradouro : endereco;
        String cid = municipio != null ? municipio : cidade;
        String ref = referenciaLocal != null ? referenciaLocal : referencia;

        if (rua != null || cid != null || bairro != null || numero != null) {
            Localizacao loc = new Localizacao();
            loc.setLogradouro(rua);
            loc.setEndereco(rua);
            loc.setNumero(numero);
            loc.setBairro(bairro);
            loc.setMunicipio(cid);
            loc.setCidade(cid);
            loc.setAvenidaProxima(avenidaProxima);
            loc.setReferenciaAvenida(referenciaAvenida);
            loc.setReferenciaLocal(ref);
            loc.setReferencia(ref);
            return loc;
        }
        return null;
    }

    public void setLocalizacao(Localizacao localizacao) {
        this.localizacao = localizacao;
    }

    public TriagemTarm getTriagemTarm() {
        if (triagemTarm != null) {
            return triagemTarm;
        }
        if (apelido != null || descricaoOcorrencia != null || respostasEspecificas != null
                || falaDoPaciente != null || respiracaoPaciente != null) {
            TriagemTarm t = new TriagemTarm();
            t.setApelido(apelido);
            t.setDescricaoOcorrencia(descricaoOcorrencia);
            if (forteValenciaSocial != null) t.setForteValenciaSocial(forteValenciaSocial);
            if (etiologiaPotencialmenteGrave != null) t.setEtiologiaPotencialmenteGrave(etiologiaPotencialmenteGrave);
            if (semiologiaPotencialmenteGrave != null) t.setSemiologiaPotencialmenteGrave(semiologiaPotencialmenteGrave);
            t.setFalaDoPaciente(falaDoPaciente);
            t.setConsegueFalar(consegueFalar);
            t.setMexeOsBracos(mexeOsBracos);
            t.setMexeAsPernas(mexeAsPernas);
            t.setRespiracaoPaciente(respiracaoPaciente);
            t.setEstaComFaltaDeAr(estaComFaltaDeAr);
            t.setCorPeleNormal(corPeleNormal);
            t.setPeleQuenteOuFria(peleQuenteOuFria);
            t.setEstaSangrando(estaSangrando);
            t.setQuantoOndeSangrando(quantoOndeSangrando);
            t.setQueixasAdicionais(queixasAdicionais);
            if (respostasEspecificas != null) {
                t.setRespostasEspecificas(respostasEspecificas);
            }
            return t;
        }
        return null;
    }

    public void setTriagemTarm(TriagemTarm triagemTarm) {
        this.triagemTarm = triagemTarm;
    }

    public String getNomeSolicitante() {
        return nomeSolicitante;
    }

    public void setNomeSolicitante(String nomeSolicitante) {
        this.nomeSolicitante = nomeSolicitante;
    }

    public String getTelefoneSolicitante() {
        return telefoneSolicitante;
    }

    public void setTelefoneSolicitante(String telefoneSolicitante) {
        this.telefoneSolicitante = telefoneSolicitante;
    }

    public String getMunicipio() {
        return municipio;
    }

    public void setMunicipio(String municipio) {
        this.municipio = municipio;
    }

    public String getCidade() {
        return cidade;
    }

    public void setCidade(String cidade) {
        this.cidade = cidade;
    }

    public String getBairro() {
        return bairro;
    }

    public void setBairro(String bairro) {
        this.bairro = bairro;
    }

    public String getLogradouro() {
        return logradouro;
    }

    public void setLogradouro(String logradouro) {
        this.logradouro = logradouro;
    }

    public String getEndereco() {
        return endereco;
    }

    public void setEndereco(String endereco) {
        this.endereco = endereco;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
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
        return referenciaLocal;
    }

    public void setReferenciaLocal(String referenciaLocal) {
        this.referenciaLocal = referenciaLocal;
    }

    public String getReferencia() {
        return referencia;
    }

    public void setReferencia(String referencia) {
        this.referencia = referencia;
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

    public Boolean getForteValenciaSocial() {
        return forteValenciaSocial;
    }

    public void setForteValenciaSocial(Boolean forteValenciaSocial) {
        this.forteValenciaSocial = forteValenciaSocial;
    }

    public Boolean getEtiologiaPotencialmenteGrave() {
        return etiologiaPotencialmenteGrave;
    }

    public void setEtiologiaPotencialmenteGrave(Boolean etiologiaPotencialmenteGrave) {
        this.etiologiaPotencialmenteGrave = etiologiaPotencialmenteGrave;
    }

    public Boolean getSemiologiaPotencialmenteGrave() {
        return semiologiaPotencialmenteGrave;
    }

    public void setSemiologiaPotencialmenteGrave(Boolean semiologiaPotencialmenteGrave) {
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

    public Map<String, Object> getRespostasEspecificas() {
        return respostasEspecificas;
    }

    public void setRespostasEspecificas(Map<String, Object> respostasEspecificas) {
        this.respostasEspecificas = respostasEspecificas;
    }

    public Cancelamento getCancelamento() {
        return cancelamento;
    }

    public void setCancelamento(Cancelamento cancelamento) {
        this.cancelamento = cancelamento;
    }

    public String getOcorrenciaAssociadaId() {
        return ocorrenciaAssociadaId;
    }

    public void setOcorrenciaAssociadaId(String ocorrenciaAssociadaId) {
        this.ocorrenciaAssociadaId = ocorrenciaAssociadaId;
    }

    public String getMotivoDesistencia() {
        return motivoDesistencia;
    }

    public void setMotivoDesistencia(String motivoDesistencia) {
        this.motivoDesistencia = motivoDesistencia;
    }

}
