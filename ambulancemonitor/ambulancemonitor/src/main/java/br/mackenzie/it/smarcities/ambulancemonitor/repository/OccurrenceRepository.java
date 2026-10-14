package br.mackenzie.it.smarcities.ambulancemonitor.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import br.mackenzie.it.smarcities.ambulancemonitor.model.Occurrence;
import br.mackenzie.it.smarcities.ambulancemonitor.model.Enums.StatusOcorrencia;

public interface OccurrenceRepository extends MongoRepository<Occurrence, String> {

    List<Occurrence> findByStatus(StatusOcorrencia status);

    List<Occurrence> findByStatusIn(List<StatusOcorrencia> statuses);

    List<Occurrence> findAllByOrderByDataHoraAberturaDesc();

    List<Occurrence> findByStatusNotInOrderByDataHoraAberturaDesc(List<StatusOcorrencia> statuses);

    List<Occurrence> findByStatusInOrderByDataHoraAberturaDesc(List<StatusOcorrencia> statuses);

    List<Occurrence> findByStatusInOrderByDataHoraFechamentoDesc(List<StatusOcorrencia> statuses);

    List<Occurrence> findByOcorrenciaAssociadaIdOrderByDataHoraAberturaDesc(String ocorrenciaAssociadaId);

    @Query("{'solicitante.telefone': {$regex: ?0, $options: 'i'}}")
    List<Occurrence> findByTelefone(String telefone);

    @Query("{'solicitante.nome': {$regex: ?0, $options: 'i'}}")
    List<Occurrence> findByNomeSolicitante(String nome);

    @Query("{$or: [{'localizacao.logradouro': {$regex: ?0, $options: 'i'}}, {'address': {$regex: ?0, $options: 'i'}}]}")
    List<Occurrence> findByLogradouro(String logradouro);
}
