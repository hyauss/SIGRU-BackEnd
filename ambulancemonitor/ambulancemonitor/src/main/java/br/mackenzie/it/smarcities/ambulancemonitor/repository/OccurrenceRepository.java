package br.mackenzie.it.smarcities.ambulancemonitor.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import br.mackenzie.it.smarcities.ambulancemonitor.model.Occurrence;
import br.mackenzie.it.smarcities.ambulancemonitor.model.Enums.StatusOcorrencia;

public interface OccurrenceRepository extends MongoRepository<Occurrence, String> {

    List<Occurrence> findByStatus(StatusOcorrencia status);

    List<Occurrence> findByStatusIn(List<StatusOcorrencia> statuses);

    List<Occurrence> findAllByOrderByDataHoraAberturaDesc();
}
