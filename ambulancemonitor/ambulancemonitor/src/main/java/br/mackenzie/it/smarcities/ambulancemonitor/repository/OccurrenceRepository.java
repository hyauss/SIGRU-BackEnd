package br.mackenzie.it.smarcities.ambulancemonitor.repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import br.mackenzie.it.smarcities.ambulancemonitor.model.Occurrence;

public interface OccurrenceRepository extends MongoRepository<Occurrence, String>{
}
