package br.mackenzie.it.smarcities.ambulancemonitor.model;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import br.mackenzie.it.smarcities.ambulancemonitor.model.Enums.StatusOcorrencia;

@Document(collection = "ocorrencias")
public class Occurrence {
    
    @Id
    private String id;

    private String motivoAbandonoCena;
    private LocalDateTime dataHoraAbandonoCena;

    // Metadados e Ciclo de Vida da Ocorrência
    private LocalDateTime dataHoraAbertura;
    private LocalDateTime dataHoraFechamento;
    private StatusOcorrencia status;
    private String tipoLigacao; // ATENDIMENTO, TROTE, ENGANO, DESISTENCIA, COBRANCA, etc.

    // 1. Dados do Solicitante (Web/TARM)
    private Solicitante solicitante;

    // 2. Endereço e Localização Estruturada (Web/TARM)
    private Localizacao localizacao;

    // 3. Triagem Clínica do TARM e Respostas Específicas do Protocolo (Web/TARM)
    private TriagemTarm triagemTarm;

    // 4. Regulação Médica (Web/MR)
    private RegulacaoMedica regulacaoMedica;

    // 5. Despacho e Alocação da Ambulância (Web/RO)
    private Despacho despacho;

    // 6. Bloco do Atendimento Móvel (Mobile/Ambulância)
    private AtendimentoMovel atendimentoMovel;

    // Horário da passagem do caso
    private LocalDateTime horarioPassagemCaso;

    // --- CAMPOS DE COMPATIBILIDADE COM O APP MOBILE ---
    // Mantidos para garantir 100% de retrocompatibilidade com o app da ambulância
    private String reportInability;
    private String ambulanceID;
    private List<Map<String, Object>> victims;
    private String occurrenceType;
    private String timeOfOccurrence;
    private String address;
    private String emergencyMotive;
    private String emergencyNature;
    private String observations;
    private String conclusionType;
    private String hospital;
    private String hospitalLocation;

    // -- CAMPO PARA VERIFICAR SE É UM CANCELAMENTO
    private Cancelamento cancelamento;

    // -- Ocorrência original associada a uma cobrança
    private String ocorrenciaAssociadaId;

    // -- Histórico de atualizações recebidas
    private List<AtualizacaoOcorrencia> atualizacoes = new ArrayList<>();

    // -- Indica que a ocorrência recebeu uma cobrança
    private boolean hasCobranca = false;

    // -- Campo do motivo da desistência
    private String motivoDesistencia;

    // Indica se a equipe da ambulância concluiu a triagem
    private boolean triageCompleted = false;

    // Risco relatado
    private RiscoRelatado riscoRelatado;

    public Occurrence() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNumeroEmergencia() {
        if (id == null || id.isBlank()) return "";
        return id.length() > 8 ? id.substring(id.length() - 8).toUpperCase() : id.toUpperCase();
    }

    public LocalDateTime getDataHoraAbertura() {
        return dataHoraAbertura;
    }

    public void setDataHoraAbertura(LocalDateTime dataHoraAbertura) {
        this.dataHoraAbertura = dataHoraAbertura;
        if (this.timeOfOccurrence == null && dataHoraAbertura != null) {
            this.timeOfOccurrence = dataHoraAbertura.toString();
        }
    }

    public StatusOcorrencia getStatus() {
        return status;
    }

    public void setStatus(StatusOcorrencia status) {
        this.status = status;
    }

    public String getTipoLigacao() {
        return tipoLigacao;
    }

    public void setTipoLigacao(String tipoLigacao) {
        this.tipoLigacao = tipoLigacao;
    }

    public Solicitante getSolicitante() {
        return solicitante;
    }

    public void setSolicitante(Solicitante solicitante) {
        this.solicitante = solicitante;
    }

    public Localizacao getLocalizacao() {
        return localizacao;
    }

    public void setLocalizacao(Localizacao localizacao) {
        this.localizacao = localizacao;
        if (localizacao != null && (this.address == null || this.address.isBlank())) {
            this.address = localizacao.formatarEnderecoCompleto();
        }
    }

    public TriagemTarm getTriagemTarm() {
        return triagemTarm;
    }

    public void setTriagemTarm(TriagemTarm triagemTarm) {
        this.triagemTarm = triagemTarm;
        if (triagemTarm != null) {
            if (this.emergencyMotive == null || this.emergencyMotive.isBlank()) {
                this.emergencyMotive = triagemTarm.getApelido();
            }
            if (this.observations == null || this.observations.isBlank()) {
                this.observations = triagemTarm.getDescricaoOcorrencia();
            }
        }
    }

    public RegulacaoMedica getRegulacaoMedica() {
        return regulacaoMedica;
    }

    public void setRegulacaoMedica(RegulacaoMedica regulacaoMedica) {
        this.regulacaoMedica = regulacaoMedica;
    }

    public Despacho getDespacho() {
        return despacho;
    }

    public void setDespacho(Despacho despacho) {
        this.despacho = despacho;
        if (despacho != null && despacho.getAmbulanciaId() != null) {
            this.ambulanceID = despacho.getAmbulanciaId();
        }
    }

    public AtendimentoMovel getAtendimentoMovel() {
        return atendimentoMovel;
    }

    public void setAtendimentoMovel(AtendimentoMovel atendimentoMovel) {
        this.atendimentoMovel = atendimentoMovel;
        if (atendimentoMovel != null) {
            this.victims = atendimentoMovel.getVictims();
            this.reportInability = atendimentoMovel.getReportInability();
            this.conclusionType = atendimentoMovel.getConclusionType();
            this.hospital = atendimentoMovel.getHospital();
            this.hospitalLocation = atendimentoMovel.getHospitalLocation();
            if (atendimentoMovel.getObservations() != null && !atendimentoMovel.getObservations().isBlank()) {
                this.observations = atendimentoMovel.getObservations();
            }
            if (atendimentoMovel.getAmbulanceId() != null) {
                this.ambulanceID = atendimentoMovel.getAmbulanceId();
            }
        }
    }

    // --- GETTERS E SETTERS DE RETROCOMPATIBILIDADE ---

    public String getReportInability() {
        return reportInability != null ? reportInability : (atendimentoMovel != null ? atendimentoMovel.getReportInability() : null);
    }
    
    public void setReportInability(String reportInability) {
        this.reportInability = reportInability;
        ensureAtendimentoMovel().setReportInability(reportInability);
    }

    public String getAmbulanceID() {
        return ambulanceID != null ? ambulanceID : (atendimentoMovel != null ? atendimentoMovel.getAmbulanceId() : null);
    }

    public void setAmbulanceID(String ambulanceID) {
        this.ambulanceID = ambulanceID;
        ensureAtendimentoMovel().setAmbulanceId(ambulanceID);
    }

    public List<Map<String, Object>> getVictims() {
        return victims != null ? victims : (atendimentoMovel != null ? atendimentoMovel.getVictims() : null);
    }

    public void setVictims(List<Map<String, Object>> victims) {
        this.victims = victims;
        ensureAtendimentoMovel().setVictims(victims);
    }

    public String getOccurrenceType() {
        return occurrenceType;
    }

    public void setOccurrenceType(String occurrenceType) {
        this.occurrenceType = occurrenceType;
    }

    public String getTimeOfOccurrence() {
        if (timeOfOccurrence != null && !timeOfOccurrence.isBlank()) {
            return timeOfOccurrence;
        }
        return dataHoraAbertura != null ? dataHoraAbertura.toString() : null;
    }

    public void setTimeOfOccurrence(String timeOfOccurrence) {
        this.timeOfOccurrence = timeOfOccurrence;
    }

    public String getAddress() {
        if (address != null && !address.isBlank()) {
            return address;
        }
        return localizacao != null ? localizacao.formatarEnderecoCompleto() : null;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Integer getNumberOfVictims() {
        List<Map<String, Object>> v = getVictims();
        return v != null ? v.size() : 0;
    }

    public String getEmergencyMotive() {
        if (emergencyMotive != null && !emergencyMotive.isBlank()) {
            return emergencyMotive;
        }
        return triagemTarm != null ? triagemTarm.getApelido() : null;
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
        if (observations != null && !observations.isBlank()) {
            return observations;
        }
        return triagemTarm != null ? triagemTarm.getDescricaoOcorrencia() : null;
    }

    public void setObservations(String observations) {
        this.observations = observations;
        ensureAtendimentoMovel().setObservations(observations);
    }

    public String getConclusionType() {
        return conclusionType != null ? conclusionType : (atendimentoMovel != null ? atendimentoMovel.getConclusionType() : null);
    }

    public void setConclusionType(String conclusionType) {
        this.conclusionType = conclusionType;
        ensureAtendimentoMovel().setConclusionType(conclusionType);
    }

    public String getHospital() {
        return hospital != null ? hospital : (atendimentoMovel != null ? atendimentoMovel.getHospital() : null);
    }

    public void setHospital(String hospital) {
        this.hospital = hospital;
        ensureAtendimentoMovel().setHospital(hospital);
    }

    public String getHospitalLocation() {
        return hospitalLocation != null ? hospitalLocation : (atendimentoMovel != null ? atendimentoMovel.getHospitalLocation() : null);
    }

    public void setHospitalLocation(String hospitalLocation) {
        this.hospitalLocation = hospitalLocation;
        ensureAtendimentoMovel().setHospitalLocation(hospitalLocation);
    }

    private AtendimentoMovel ensureAtendimentoMovel() {
        if (this.atendimentoMovel == null) {
            this.atendimentoMovel = new AtendimentoMovel();
        }
        return this.atendimentoMovel;
    }

    // -- GETTER E SETTER DO CANCELAMENTO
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

    public List<AtualizacaoOcorrencia> getAtualizacoes() {
        return atualizacoes;
    }

    public void setAtualizacoes(List<AtualizacaoOcorrencia> atualizacoes) {
        this.atualizacoes = atualizacoes;
    }

    public boolean isHasCobranca() {
        return hasCobranca;
    }

    public void setHasCobranca(boolean hasCobranca) {
        this.hasCobranca = hasCobranca;
    }

    public String getMotivoDesistencia() {
        return motivoDesistencia;
    }

    public void setMotivoDesistencia(String motivoDesistencia) {
        this.motivoDesistencia = motivoDesistencia;
    }

    public LocalDateTime getDataHoraFechamento() {
        return dataHoraFechamento;
    }

    public void setDataHoraFechamento(LocalDateTime dataHoraFechamento) {
        this.dataHoraFechamento = dataHoraFechamento;
    }

    public boolean isTriageCompleted() {
        return triageCompleted;
    }

    public void setTriageCompleted(boolean triageCompleted) {
        this.triageCompleted = triageCompleted;
    }

    public LocalDateTime getHorarioPassagemCaso() {
        return horarioPassagemCaso;
    }

    public void setHorarioPassagemCaso(LocalDateTime horarioPassagemCaso) {
        this.horarioPassagemCaso = horarioPassagemCaso;
    }

    public RiscoRelatado getRiscoRelatado() {
        return riscoRelatado;
    }

    public void setRiscoRelatado(RiscoRelatado riscoRelatado) {
        this.riscoRelatado = riscoRelatado;
    }

    public String getMotivoAbandonoCena() {
        return motivoAbandonoCena;
    }

    public void setMotivoAbandonoCena(String motivoAbandonoCena) {
        this.motivoAbandonoCena = motivoAbandonoCena;
    }

    public LocalDateTime getDataHoraAbandonoCena() {
        return dataHoraAbandonoCena;
    }

    public void setDataHoraAbandonoCena(LocalDateTime dataHoraAbandonoCena) {
        this.dataHoraAbandonoCena = dataHoraAbandonoCena;
    }
}
