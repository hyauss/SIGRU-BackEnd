package br.mackenzie.it.smarcities.ambulancemonitor.repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import br.mackenzie.it.smarcities.ambulancemonitor.model.AmbulanceTracking;

public interface AmbulanceTrackingRepository extends MongoRepository<AmbulanceTracking, String>{
    public AmbulanceTracking findByid(String id);
    
}