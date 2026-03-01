package br.mackenzie.it.smarcities.ambulancemonitor.repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import br.mackenzie.it.smarcities.ambulancemonitor.model.Socorrista;

public interface SocorristaRepository extends MongoRepository<Socorrista, String>{
    public Socorrista findByrg(String rg);
    public Socorrista findByid(String id);
    
}
