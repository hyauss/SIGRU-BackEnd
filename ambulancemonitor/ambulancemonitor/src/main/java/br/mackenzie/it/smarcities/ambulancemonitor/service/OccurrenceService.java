package br.mackenzie.it.smarcities.ambulancemonitor.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import br.mackenzie.it.smarcities.ambulancemonitor.dto.OccurrenceDTO;
import br.mackenzie.it.smarcities.ambulancemonitor.model.Ambulance;
import br.mackenzie.it.smarcities.ambulancemonitor.model.Occurrence;
import br.mackenzie.it.smarcities.ambulancemonitor.model.Enums.AmbulanceStatus;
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

            if (dto.conclusionType() != null) {
                occurrence.setConclusionType(dto.conclusionType());
            }

            if (dto.hospital() != null) {
                occurrence.setHospital(dto.hospital());
            }

            if (dto.hospitalLocation() != null) {
                occurrence.setHospitalLocation(dto.hospitalLocation());
            }

            if (dto.occurrenceType() != null) {
                occurrence.setOccurrenceType(dto.occurrenceType());
            }

            if (dto.address() != null) {
                occurrence.setAddress(dto.address());
            }

            if (dto.emergencyMotive() != null) {
                occurrence.setEmergencyMotive(dto.emergencyMotive());
            }

            if (dto.emergencyNature() != null) {
                occurrence.setEmergencyNature(dto.emergencyNature());
            }

            if (dto.observations() != null) {
                occurrence.setObservations(dto.observations());
            }

            return occurrenceRepository.save(occurrence);
        }

        public Occurrence getByPlaca(String placa) {
            // 1. Busca a ambulância pela placa
            Ambulance ambulance = ambulanceRepository.findByplaca(placa);
            if (ambulance == null) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Ambulância não encontrada");
            }

            // 2. Se a ambulância está disponível, não possui ocorrência ativa em andamento
            if (ambulance.getStatus() == AmbulanceStatus.available) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Ambulância disponível, nenhuma ocorrência em andamento");
            }

            // 3. Extrai o occurrenceId vinculado à ambulância
            String occurrenceId = ambulance.getOccurrenceId();
            if (occurrenceId == null || occurrenceId.isBlank()) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Nenhuma ocorrência atribuída a esta ambulância");
            }

            // 3. Busca a ocorrência pelo ID extraído
            return occurrenceRepository.findById(occurrenceId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ocorrência não encontrada"));
        }
}
