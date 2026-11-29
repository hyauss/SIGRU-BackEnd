//Displays

package br.mackenzie.it.smarcities.ambulancemonitor.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import br.mackenzie.it.smarcities.ambulancemonitor.model.Victim;
import br.mackenzie.it.smarcities.ambulancemonitor.service.VictimService;

@RestController
public class VictimController {
    @Autowired
    private VictimService victimService;

    @GetMapping("/victim/byId/{id}")
    public Victim getVictimById(@PathVariable String id){
        return this.victimService.getVictimById(id);
    }

    @GetMapping("/victim/byRg/{rg}")
    public Victim getVictimByRg(@PathVariable String rg){
        return this.victimService.getVictimByRg(rg);
    }
    
    @GetMapping("/victim")
    public List getAllVictims(){
        return this.victimService.getAllVictims();
    }
    
    @GetMapping("/victim/verifyConditions/{placa}")
    public int getVerifyConditions(@PathVariable String placa){
            return this.victimService.verifyConditions(placa);
        }

     @PostMapping("/victim")
    public String addVictim(@RequestBody Victim vitima){
        return this.victimService.save(vitima);
    }
   

}
