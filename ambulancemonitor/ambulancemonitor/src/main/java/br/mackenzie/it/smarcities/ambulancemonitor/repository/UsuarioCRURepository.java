package br.mackenzie.it.smarcities.ambulancemonitor.repository;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import br.mackenzie.it.smarcities.ambulancemonitor.model.UsuarioCRU;

public interface UsuarioCRURepository extends MongoRepository<UsuarioCRU, String>{
    Optional<UsuarioCRU> findByEmail(String email);
    public UsuarioCRU findByid(String id);
    
}
