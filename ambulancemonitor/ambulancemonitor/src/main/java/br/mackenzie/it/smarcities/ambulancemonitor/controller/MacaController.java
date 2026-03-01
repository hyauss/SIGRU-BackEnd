package br.mackenzie.it.smarcities.ambulancemonitor.controller;

import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.mackenzie.it.smarcities.ambulancemonitor.model.MacaModel;


@RestController
@RequestMapping("/macas") // agrupa os endpoints
public class MacaController {

    @PatchMapping("/atualizarStatus/{macaId}")
    public void MacaModel(@RequestBody MacaModel maca,@PathVariable String id) {
        //return this.ambulanceTrackingService.save(ambulance);
    }
}
