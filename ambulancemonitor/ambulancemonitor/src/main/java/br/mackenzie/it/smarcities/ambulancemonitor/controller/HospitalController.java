package br.mackenzie.it.smarcities.ambulancemonitor.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.mackenzie.it.smarcities.ambulancemonitor.model.Hospital;
import br.mackenzie.it.smarcities.ambulancemonitor.repository.HospitalRepository;

@RestController
@RequestMapping("/hospitais")
public class HospitalController {

    private final HospitalRepository hospitalRepository;

    public HospitalController(HospitalRepository hospitalRepository) {
        this.hospitalRepository = hospitalRepository;
    }

    @GetMapping
    public List<Hospital> listar() {
        return hospitalRepository.findByAtivoTrueOrderByNomeAsc();
    }
}