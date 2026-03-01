package br.mackenzie.it.smarcities.ambulancemonitor.repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import br.mackenzie.it.smarcities.ambulancemonitor.model.Victim;

public interface VictimRepository extends MongoRepository<Victim, String>{
    public Victim findByid(String id);
    public Victim findByRG(String rg);
}
