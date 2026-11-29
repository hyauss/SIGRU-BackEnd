package br.mackenzie.it.smarcities.ambulancemonitor.service;

import java.util.List;
import java.util.Scanner;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import br.mackenzie.it.smarcities.ambulancemonitor.model.Socorrista;
import br.mackenzie.it.smarcities.ambulancemonitor.repository.SocorristaRepository;

@Service
public class SocorristaService {
    Scanner input = new Scanner(System.in);

    @Autowired
    private SocorristaRepository socorristaRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;
    
    public SocorristaService(){
    }

    public Socorrista save(Socorrista socorrista){
        socorrista.setSenha(
                    passwordEncoder.encode(socorrista.getSenha()));
        return this.socorristaRepository.save(socorrista);
    }

    public Socorrista getSocorristaByCPF(String CPF){
        Socorrista socorrista = socorristaRepository.findByCPF(CPF).orElse(null);
        if(socorrista != null){
            return socorrista;
        }
        return null;
    }

    public Socorrista getSocorristaById(String id){
        Socorrista socorrista = socorristaRepository.findByid(id);
        if(socorrista != null){
            return socorrista;
        }
        return null;
    }

    public List getAllSocorristas(){
        return this.socorristaRepository.findAll();
    }
    

}


















