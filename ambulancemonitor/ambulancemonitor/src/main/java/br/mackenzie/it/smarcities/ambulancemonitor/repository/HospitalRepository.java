package br.mackenzie.it.smarcities.ambulancemonitor.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import br.mackenzie.it.smarcities.ambulancemonitor.model.Hospital;

public interface HospitalRepository extends MongoRepository<Hospital, String> {

    List<Hospital> findByAtivoTrueOrderByNomeAsc();
}