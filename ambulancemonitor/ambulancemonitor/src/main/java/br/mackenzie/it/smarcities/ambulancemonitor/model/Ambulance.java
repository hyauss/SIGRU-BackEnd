package br.mackenzie.it.smarcities.ambulancemonitor.model;

import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import br.mackenzie.it.smarcities.ambulancemonitor.model.Enums.AmbulanceStatus;
import br.mackenzie.it.smarcities.ambulancemonitor.model.Enums.TipoAmbulancia;

@Document("Ambulances")
public class Ambulance {

    // Variaveis de Ambiente

    @Id
    public String id;

    private Integer rpm;
    private Integer velocidade;
    private Double nivelDeCombustivel;
    private Double fluxoDeArEntrada;
    private Integer temperaturaLiqArrefecimento;
    private Integer temperaturaOleo;
    private Integer pressaoColetorAdmissao;
    private Double tensaoBateria;
    private Integer pressaoCombustivel;
    private Double posicaoAcelerador;
    private String numeroIdentificacao;
    private String indicadorTestes;
    private String nivelEmissao;
    private String falhas;
    private String airbag;
    private String controleEstabilidade;
    private Double latitude;
    private Double longitude;
    private Integer situacaoEmergencia;
    private String cpfSocorrista;
    private String idVitima;
    private LocalDateTime dataHora;
    private TipoAmbulancia tipo;
    private AmbulanceStatus status;
    private String occurrenceId;

    @Indexed(unique = true)
    private String placa;

    // Getters e Setters

     public String getOccurrenceId() {
        return occurrenceId;
    }

    public void setOccurrenceId(String occurrenceId) {
        this.occurrenceId = occurrenceId;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Integer getRpm() {
        return rpm;
    }

    public void setRpm(Integer rpm) {
        this.rpm = rpm;
    }

    public Integer getVelocidade() {
        return velocidade;
    }

    public void setVelocidade(Integer velocidade) {
        this.velocidade = velocidade;
    }

    public Double getNivelDeCombustivel() {
        return nivelDeCombustivel;
    }

    public void setNivelDeCombustivel(Double nivelDeCombustivel) {
        this.nivelDeCombustivel = nivelDeCombustivel;
    }

    public Double getFluxoDeArEntrada() {
        return fluxoDeArEntrada;
    }

    public void setFluxoDeArEntrada(Double fluxoDeArEntrada) {
        this.fluxoDeArEntrada = fluxoDeArEntrada;
    }

    public Integer getTemperaturaLiqArrefecimento() {
        return temperaturaLiqArrefecimento;
    }

    public void setTemperaturaLiqArrefecimento(Integer temperaturaLiqArrefecimento) {
        this.temperaturaLiqArrefecimento = temperaturaLiqArrefecimento;
    }

    public Integer getTemperaturaOleo() {
        return temperaturaOleo;
    }

    public void setTemperaturaOleo(Integer temperaturaOleo) {
        this.temperaturaOleo = temperaturaOleo;
    }

    public Integer getPressaoColetorAdmissao() {
        return pressaoColetorAdmissao;
    }

    public void setPressaoColetorAdmissao(Integer pressaoColetorAdmissao) {
        this.pressaoColetorAdmissao = pressaoColetorAdmissao;
    }

    public Double getTensaoBateria() {
        return tensaoBateria;
    }

    public void setTensaoBateria(Double tensaoBateria) {
        this.tensaoBateria = tensaoBateria;
    }

    public Integer getPressaoCombustivel() {
        return pressaoCombustivel;
    }

    public void setPressaoCombustivel(Integer pressaoCombustivel) {
        this.pressaoCombustivel = pressaoCombustivel;
    }

    public Double getPosicaoAcelerador() {
        return posicaoAcelerador;
    }

    public void setPosicaoAcelerador(Double posicaoAcelerador) {
        this.posicaoAcelerador = posicaoAcelerador;
    }

    public String getNumeroIdentificacao() {
        return numeroIdentificacao;
    }

    public void setNumeroIdentificacao(String numeroIdentificacao) {
        this.numeroIdentificacao = numeroIdentificacao;
    }

    public String getIndicadorTestes() {
        return indicadorTestes;
    }

    public void setIndicadorTestes(String indicadorTestes) {
        this.indicadorTestes = indicadorTestes;
    }

    public String getNivelEmissao() {
        return nivelEmissao;
    }

    public void setNivelEmissao(String nivelEmissao) {
        this.nivelEmissao = nivelEmissao;
    }

    public String getFalhas() {
        return falhas;
    }

    public void setFalhas(String falhas) {
        this.falhas = falhas;
    }

    public String getAirbag() {
        return airbag;
    }

    public void setAirbag(String airbag) {
        this.airbag = airbag;
    }

    public String getControleEstabilidade() {
        return controleEstabilidade;
    }

    public void setControleEstabilidade(String controleEstabilidade) {
        this.controleEstabilidade = controleEstabilidade;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public Integer getSituacaoEmergencia() {
        return situacaoEmergencia;
    }

    public void setSituacaoEmergencia(Integer situacaoEmergencia) {
        this.situacaoEmergencia = situacaoEmergencia;
    }

    public String getCpfSocorrista() {
        return cpfSocorrista;
    }

    public void setCpfSocorrista(String cpfSocorrista) {
        this.cpfSocorrista = cpfSocorrista;
    }

    public String getIdVitima() {
        return idVitima;
    }

    public void setIdVitima(String idVitima) {
        this.idVitima = idVitima;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public void setDataHora(LocalDateTime dataHora) {
        this.dataHora = dataHora;
    }

    public String getPlaca() {
        return placa;
    }

    public void setPlaca(String placa) {
        this.placa = placa;
    }

    public TipoAmbulancia getTipo() {
        return tipo;
    }

    public void setTipo(TipoAmbulancia tipo) {
        this.tipo = tipo;
    }

    public AmbulanceStatus getStatus() {
        return status;
    }

    public void setStatus(AmbulanceStatus status) {
        this.status = status;
    }

      // Construtores

    public Ambulance(String id, Integer rpm, Integer velocidade, Double nivelDeCombustivel, Double fluxoDeArEntrada,
            Integer temperaturaLiqArrefecimento, Integer temperaturaOleo, Integer pressaoColetorAdmissao,
            Double tensaoBateria, Integer pressaoCombustivel, Double posicaoAcelerador, String numeroIdentificacao,
            String indicadorTestes, String nivelEmissao, String falhas, String airbag, String controleEstabilidade,
            Double latitude, Double longitude, Integer situacaoEmergencia, String cpfSocorrista, String idVitima,
            LocalDateTime dataHora, TipoAmbulancia tipo, AmbulanceStatus status, String placa) {
        this.id = id;
        this.rpm = rpm;
        this.velocidade = velocidade;
        this.nivelDeCombustivel = nivelDeCombustivel;
        this.fluxoDeArEntrada = fluxoDeArEntrada;
        this.temperaturaLiqArrefecimento = temperaturaLiqArrefecimento;
        this.temperaturaOleo = temperaturaOleo;
        this.pressaoColetorAdmissao = pressaoColetorAdmissao;
        this.tensaoBateria = tensaoBateria;
        this.pressaoCombustivel = pressaoCombustivel;
        this.posicaoAcelerador = posicaoAcelerador;
        this.numeroIdentificacao = numeroIdentificacao;
        this.indicadorTestes = indicadorTestes;
        this.nivelEmissao = nivelEmissao;
        this.falhas = falhas;
        this.airbag = airbag;
        this.controleEstabilidade = controleEstabilidade;
        this.latitude = latitude;
        this.longitude = longitude;
        this.situacaoEmergencia = situacaoEmergencia;
        this.cpfSocorrista = cpfSocorrista;
        this.idVitima = idVitima;
        this.dataHora = dataHora;
        this.tipo = tipo;
        this.status = status;
        this.placa = placa;
    }

     public Ambulance() {
    
    }

    @Override
public String toString() {
    return "Ambulance{" +
            "rpm=" + rpm +
            ", velocidade=" + velocidade +
            ", nivelDeCombustivel=" + nivelDeCombustivel +
            ", cpfSocorrista='" + cpfSocorrista + '\'' +
            ", placa='" + placa + '\'' +
            '}';
}
}
