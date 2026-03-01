package br.mackenzie.it.smarcities.ambulancemonitor.service;

import java.util.List;
import java.util.Scanner;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import br.mackenzie.it.smarcities.ambulancemonitor.model.Ambulance;
import br.mackenzie.it.smarcities.ambulancemonitor.model.Victim;
import br.mackenzie.it.smarcities.ambulancemonitor.repository.AmbulanceRepository;
import br.mackenzie.it.smarcities.ambulancemonitor.repository.VictimRepository;

@Service
public class VictimService {
    Scanner input = new Scanner(System.in);

    @Autowired
    private VictimRepository victimRepository;
    @Autowired
    private AmbulanceRepository ambulanceRepository;

    public VictimService() {
    }

    public String save(Victim vitima){
        vitima.setEstado( vitima.getAlarmeFrequenciaCardiaca() + vitima.getAlarmePressaoArterial()
                        + vitima.getAlarmeFrequenciaRespiratoria() + vitima.getAlarmeSaturacaoOxigenio());
        this.victimRepository.save(vitima);
        return vitima.getId();
    }
    
    public Victim getVictimById(String id) {
        Victim victim = victimRepository.findByid(id);
        if (victim != null) {
            return victim;
        }
        return null;
    }

    public Victim getVictimByRg(String rg) {
        Victim victim = victimRepository.findByRG(rg);
        if (victim != null) {
            return victim;
        }
        return null;
    }

    public List getAllVictims() {
        return this.victimRepository.findAll();
    }

    public int verifyConditions(String placa) {
        Ambulance ambulance = ambulanceRepository.findByplaca(placa);
        if (ambulance != null) {
            Victim victim = getVictimById(ambulance.getIdVitima());
            if (victim != null) {
                int alarmes = victim.getAlarmeFrequenciaCardiaca()
                        + victim.getAlarmePressaoArterial()
                        + victim.getAlarmeSaturacaoOxigenio()
                        + victim.getAlarmeFrequenciaRespiratoria();
                victim.setEstado(alarmes);
                return alarmes;
            }
            return -99;
        }
        return -89;
    }

}
