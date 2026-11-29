package br.mackenzie.it.smarcities.ambulancemonitor.repository;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import br.mackenzie.it.smarcities.ambulancemonitor.model.Socorrista;

public interface SocorristaRepository extends MongoRepository<Socorrista, String>{
    Optional<Socorrista> findByCPF(String CPF);
    public Socorrista findByid(String id);
    
}
