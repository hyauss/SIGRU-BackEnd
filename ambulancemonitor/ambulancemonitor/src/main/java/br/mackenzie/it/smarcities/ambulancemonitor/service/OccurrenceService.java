package br.mackenzie.it.smarcities.ambulancemonitor.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import br.mackenzie.it.smarcities.ambulancemonitor.dto.OccurrenceDTO;
import br.mackenzie.it.smarcities.ambulancemonitor.model.Ambulance;
import br.mackenzie.it.smarcities.ambulancemonitor.model.Occurrence;
import br.mackenzie.it.smarcities.ambulancemonitor.repository.AmbulanceRepository;
import br.mackenzie.it.smarcities.ambulancemonitor.repository.OccurrenceRepository;

@Service
    public class OccurrenceService {

        private final OccurrenceRepository occurrenceRepository;
        private final AmbulanceRepository ambulanceRepository;

        public OccurrenceService(OccurrenceRepository occurrenceRepository, AmbulanceRepository ambulanceRepository) {
            this.occurrenceRepository = occurrenceRepository;
            this.ambulanceRepository = ambulanceRepository;
        }

        public Occurrence patch(String placa, OccurrenceDTO dto) {
            // 1. Busca a ambulância pela placa
            Ambulance ambulance = ambulanceRepository.findByplaca(placa);
            if (ambulance == null) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Ambulância não encontrada");
            }

            // 2. Extrai o occurrenceId vinculado à ambulância
            String occurrenceId = ambulance.getOccurrenceId();
            if (occurrenceId == null || occurrenceId.isBlank()) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Nenhuma ocorrência atribuída a esta ambulância");
            }

            // 3. Busca a ocorrência pelo ID extraído
            Occurrence occurrence = occurrenceRepository.findById(occurrenceId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ocorrência não encontrada"));

            // 4. Atualiza os campos do DTO
            if (dto.inability() != null) {
                occurrence.setReportInability(dto.inability());
            }

            if (dto.victims() != null) {
                occurrence.setVictims(dto.victims());
            }

            return occurrenceRepository.save(occurrence);
        }

        public Occurrence getByPlaca(String placa) {
            // 1. Busca a ambulância pela placa
            Ambulance ambulance = ambulanceRepository.findByplaca(placa);
            if (ambulance == null) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Ambulância não encontrada");
            }

            // 2. Extrai o occurrenceId vinculado à ambulância
            String occurrenceId = ambulance.getOccurrenceId();
            if (occurrenceId == null || occurrenceId.isBlank()) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Nenhuma ocorrência atribuída a esta ambulância");
            }

            // 3. Busca a ocorrência pelo ID extraído
            return occurrenceRepository.findById(occurrenceId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ocorrência não encontrada"));
        }
}
