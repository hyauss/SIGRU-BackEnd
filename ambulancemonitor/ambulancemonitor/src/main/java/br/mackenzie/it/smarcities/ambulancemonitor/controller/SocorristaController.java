//Displays

package br.mackenzie.it.smarcities.ambulancemonitor.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import br.mackenzie.it.smarcities.ambulancemonitor.model.Socorrista;
import br.mackenzie.it.smarcities.ambulancemonitor.service.SocorristaService;

@RestController
public class SocorristaController {
    @Autowired
    private SocorristaService socorristaService;

    @GetMapping("/socorrista/byCPF/{CPF}")
    public Socorrista getSocorristaByRG(@PathVariable String CPF){
        return this.socorristaService.getSocorristaByCPF(CPF);
    }

    @GetMapping("/socorrista/byId/{id}")
    public Socorrista getSocorristaById(@PathVariable String id){
        return this.socorristaService.getSocorristaById(id);
    }

    @GetMapping("/socorrista")
    public List getAllSocorristas(){
        return this.socorristaService.getAllSocorristas();
    }

    @PostMapping("/socorrista")
    public void addSocorrista(@RequestBody Socorrista socorrista){
        this.socorristaService.save(socorrista);
    }
}