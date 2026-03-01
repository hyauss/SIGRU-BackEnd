package br.mackenzie.it.smarcities.ambulancemonitor.repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import br.mackenzie.it.smarcities.ambulancemonitor.model.Ambulance;

public interface AmbulanceRepository extends MongoRepository<Ambulance, String>{
    public Ambulance findByplaca(String placa);
    public Ambulance findByid(String id);
    
}
