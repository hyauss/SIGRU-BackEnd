package br.mackenzie.it.smarcities.ambulancemonitor.service;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import br.mackenzie.it.smarcities.ambulancemonitor.model.Ambulance;
import br.mackenzie.it.smarcities.ambulancemonitor.model.AmbulanceTracking;
import br.mackenzie.it.smarcities.ambulancemonitor.model.Socorrista;
import br.mackenzie.it.smarcities.ambulancemonitor.model.Victim;
import br.mackenzie.it.smarcities.ambulancemonitor.repository.AmbulanceTrackingRepository;
import br.mackenzie.it.smarcities.ambulancemonitor.repository.VictimRepository;

@Service
public class AmbulanceTrackingService {

    @Autowired
    private AmbulanceTrackingRepository ambulanceTrackingRepository;

    @Autowired
    private VictimRepository victimRepository;

    @Autowired
    private VictimService victimService;

    @Autowired
    private AmbulanceService ambulanceService;

    @Autowired
    private SocorristaService socorristaService;

    public Boolean save(AmbulanceTracking tracking) {
        Ambulance ambulanceObj = ambulanceService.getAmbulanceByPlaca(tracking.getPlacaAmbulance());
        Socorrista socorristaObj = socorristaService.getSocorristaByCPF(tracking.getCPFSocorrista());
        Victim vitimaObj = victimService.getVictimById(tracking.getIdVictim());
        int estado=0;
        if(vitimaObj!=null){
            estado = vitimaObj.getAlarmeFrequenciaCardiaca() + vitimaObj.getAlarmeFrequenciaRespiratoria()
                + vitimaObj.getAlarmePressaoArterial() + vitimaObj.getAlarmeSaturacaoOxigenio();
        }
        if (ambulanceObj != null && socorristaObj != null) {
            ambulanceObj.setCpfSocorrista(tracking.getCPFSocorrista());
            ambulanceObj.setIdVitima(tracking.getIdVictim());
            if (tracking.getDataHora() == null) {
                ambulanceObj.setDataHora(LocalDateTime.now());
            } else {
                ambulanceObj.setDataHora(tracking.getDataHora());
            }
            ambulanceObj.setRpm(tracking.getRpm());
            ambulanceObj.setVelocidade(tracking.getVelocidade());
            ambulanceObj.setNivelDeCombustivel(tracking.getNivelDeCombustivel());
            ambulanceObj.setFluxoDeArEntrada(tracking.getFluxoDeArEntrada());
            ambulanceObj.setTemperaturaLiqArrefecimento(tracking.getTemperaturaLiqArrefecimento());
            ambulanceObj.setTemperaturaOleo(tracking.getTemperaturaOleo());
            ambulanceObj.setPressaoColetorAdmissao(tracking.getPressaoColetorAdmissao());
            ambulanceObj.setTensaoBateria(tracking.getTensaoBateria());
            ambulanceObj.setPressaoCombustivel(tracking.getPressaoCombustivel());
            ambulanceObj.setPosicaoAcelerador(tracking.getPosicaoAcelerador());
            ambulanceObj.setNumeroIdentificacao(tracking.getNumeroIdentificacao());
            ambulanceObj.setIndicadorTestes(tracking.getIndicadorTestes());
            ambulanceObj.setNivelEmissao(tracking.getNivelEmissao());
            ambulanceObj.setFalhas(tracking.getFalhas());
            ambulanceObj.setAirbag(tracking.getAirbag());
            ambulanceObj.setControleEstabilidade(tracking.getControleEstabilidade());
            ambulanceObj.setLatitude(tracking.getLatitude());
            ambulanceObj.setLongitude(tracking.getLongitude());
            if (estado >= 1) {
                ambulanceObj.setSituacaoEmergencia(1);
            }else{
                ambulanceObj.setSituacaoEmergencia(0);
            }
            ambulanceService.save(ambulanceObj);
            ambulanceTrackingRepository.save(tracking);
            return true;
        } else {
            return false;
        }
    }

    public Boolean verificao(String placa, String CPF) {
        Ambulance ambulance = ambulanceService.getAmbulanceByPlaca(placa);
        Socorrista socorrista = socorristaService.getSocorristaByCPF(CPF);

        if (ambulance != null && socorrista != null) {
            return true;
        } else {
            return false;
        }

    }

}
