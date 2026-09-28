//Displays

package br.mackenzie.it.smarcities.ambulancemonitor.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.mackenzie.it.smarcities.ambulancemonitor.model.Ambulance;
import br.mackenzie.it.smarcities.ambulancemonitor.service.AmbulanceService;
import br.mackenzie.it.smarcities.ambulancemonitor.websocket.AmbulanceWebSocketHandler;

@RestController
public class AmbulanceController {
    @Autowired
    private AmbulanceService ambulanceService;

    @Autowired
    private AmbulanceWebSocketHandler webSocketHandler;
    
    @GetMapping("/ambulance/byPlaca/{placa}")
    public Ambulance getAmbulaceByPlaca(@PathVariable String placa) {
        return this.ambulanceService.getAmbulanceByPlaca(placa);
    }

    @GetMapping("/ambulance/byId/{id}")
    public Ambulance getAmbulaceById(@PathVariable String id) {
        return this.ambulanceService.getAmbulanceById(id);
    }

    @GetMapping("/ambulance")
    public List getAllAmbulances() {
        return this.ambulanceService.getAllAmbulances();
    }

    @GetMapping("/ambulance/isReady/{placa}")
    public boolean getAmbulanceIsReady(@PathVariable String placa) {
        return ambulanceService.isReady(placa);
    }

    @GetMapping("/ambulance/howFar/{placa}")
    public double getAmbulanceHowfar(@PathVariable String placa, @RequestParam double latLocal,
            @RequestParam double longLocal) {
        return ambulanceService.howFar(placa, latLocal, longLocal);
    }

    @GetMapping("/ambulance/hasEmergency/{placa}")
    public boolean getHasEmergency(@PathVariable String placa) {
        return ambulanceService.hasEmergency(placa);
    }

    @GetMapping("/ambulance/openToCall/{placa}")
    public boolean getOpenToCall(@PathVariable String placa) {
        return ambulanceService.openToCall(placa);
    }

    @GetMapping("/ambulance/emergencyPriority/{placa}")
    public int getEmergencePriority(@PathVariable String placa) {
        return ambulanceService.emergencyPriority(placa);
    }

    @PostMapping("/ambulance")
    public void addAmbulance(@RequestBody Ambulance ambulance) {
        this.ambulanceService.save(ambulance);
    }

    @GetMapping("/teste/{ambulanceId}")
    public void teste(@PathVariable String ambulanceId) {
        webSocketHandler.sendToAmbulance(
                ambulanceId,
                """
                {
                    "id": "123",
                    "occurrenceType": "ONGOING",
                    "address": "Rua Teste, 123"
                }
                """);
    }
}
