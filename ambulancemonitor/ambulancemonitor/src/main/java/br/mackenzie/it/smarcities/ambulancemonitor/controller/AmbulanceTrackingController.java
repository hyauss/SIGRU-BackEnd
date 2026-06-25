package br.mackenzie.it.smarcities.ambulancemonitor.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import br.mackenzie.it.smarcities.ambulancemonitor.model.AmbulanceTracking;
import br.mackenzie.it.smarcities.ambulancemonitor.service.AmbulanceTrackingService;

@RestController
public class AmbulanceTrackingController {
    @Autowired
    private AmbulanceTrackingService ambulanceTrackingService;

    @GetMapping("/ambulanceTracking/verificacao/{placa}/{CPF}")
    public Boolean verificacao(@PathVariable String placa, @PathVariable String CPF) {
        return this.ambulanceTrackingService.verificao(placa, CPF);
    }

    @PostMapping("/ambulanceTracking")
    public Boolean addAmbulanceTracking(@RequestBody AmbulanceTracking ambulance) {
       return this.ambulanceTrackingService.save(ambulance);
    }
}
