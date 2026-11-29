//Displays

package br.mackenzie.it.smarcities.ambulancemonitor.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.auth0.jwt.JWT;
import com.auth0.jwt.interfaces.DecodedJWT;

import br.mackenzie.it.smarcities.ambulancemonitor.dto.AmbulanceUpdateDTO;
import br.mackenzie.it.smarcities.ambulancemonitor.model.Ambulance;
import br.mackenzie.it.smarcities.ambulancemonitor.service.AmbulanceService;
import br.mackenzie.it.smarcities.ambulancemonitor.websocket.AmbulanceWebSocketHandler;
import jakarta.servlet.http.HttpServletRequest;

@RequestMapping("/ambulance")
@RestController
public class AmbulanceController {
    @Autowired
    private AmbulanceService ambulanceService;

    @Autowired
    private AmbulanceWebSocketHandler webSocketHandler;

    @GetMapping("/byPlaca/{placa}")
    public Ambulance getAmbulaceByPlaca(@PathVariable String placa) {
        return this.ambulanceService.getAmbulanceByPlaca(placa);
    }

    @GetMapping("/byId/{id}")
    public Ambulance getAmbulaceById(@PathVariable String id) {
        return this.ambulanceService.getAmbulanceById(id);
    }

    @GetMapping("")
    public List getAllAmbulances() {
        return this.ambulanceService.getAllAmbulances();
    }

    @GetMapping("/isReady/{placa}")
    public boolean getAmbulanceIsReady(@PathVariable String placa) {
        return ambulanceService.isReady(placa);
    }

    @GetMapping("/howFar/{placa}")
    public double getAmbulanceHowfar(@PathVariable String placa, @RequestParam double latLocal,
            @RequestParam double longLocal) {
        return ambulanceService.howFar(placa, latLocal, longLocal);
    }

    @GetMapping("/hasEmergency/{placa}")
    public boolean getHasEmergency(@PathVariable String placa) {
        return ambulanceService.hasEmergency(placa);
    }

    @GetMapping("/openToCall/{placa}")
    public boolean getOpenToCall(@PathVariable String placa) {
        return ambulanceService.openToCall(placa);
    }

    @GetMapping("/emergencyPriority/{placa}")
    public int getEmergencePriority(@PathVariable String placa) {
        return ambulanceService.emergencyPriority(placa);
    }

    @PostMapping("")
    public void addAmbulance(@RequestBody Ambulance ambulance) {
        this.ambulanceService.save(ambulance);
    }

    @PatchMapping("/patch")
    public ResponseEntity<Ambulance> patch(
            HttpServletRequest request,
            @RequestBody  AmbulanceUpdateDTO dto) {

            String token = request.getHeader("Authorization").substring(7);

            DecodedJWT decoded = JWT.decode(token);

            String placa = decoded.getClaim("ambulancePlate").asString();
        return ResponseEntity.ok(
            ambulanceService.patch(placa, dto)
        );
}

    @GetMapping("/teste/{ambulancePlate}")
    public void teste(
            @PathVariable String ambulancePlate,
            @RequestParam(required = false, defaultValue = "cancelada") String cenario) {

        String payloadCancelada = """
                {
                    "id": "123456",
                    "status": "CANCELADA",
                    "occurrenceType": "CANCELLED",
                    "timeOfOccurrence": "2026-09-28T10:30:00-03:00",
                    "address": "Rua Teste, 123 - São Paulo, SP",
                    "numberOfVictims": 2,
                    "emergencyMotive": "Acidente de trânsito",
                    "emergencyNature": "Colisão entre veículos",
                    "observations": "Ocorrência cancelada pelo solicitante antes da chegada da equipe.",
                    "cancelamento": {
                        "motivo": "DESISTENCIA",
                        "descricao": "Solicitante informou que a vítima já foi socorrida por terceiros no local."
                    },
                    "victims": [
                        {
                            "id": "patient-001",
                            "name": "Pedro Silva",
                            "age": 32,
                            "dateOfBirth": "1994-03-15T00:00:00-03:00",
                            "bloodType": "oPositive",
                            "biologicalSex": "male",
                            "documentType": "cpf",
                            "documentNumber": "12345678900",
                            "ethnicity": "parda",
                            "mainComplaint": "Dor no braço direito",
                            "eventSituation": "Vítima encontrada dentro do veículo",
                            "pacientLocWhenFound": "Banco do motorista",
                            "pacientClothesWhenFound": "Camiseta e calça",
                            "riscClassification": "yellow",
                            "isBleeding": false,
                            "eyeOpening": "espontaneo",
                            "verbalResponse": "oriented",
                            "motorResponse": "obeysCommands",
                            "pupillaryReactivity": "bothReact",
                            "bloodPressureMmHg": 120,
                            "pulsePressureMmHg": 80,
                            "heartRateBpm": 82,
                            "respiratoryRateMrm": 18,
                            "capillaryBloodGlucoseMgDL": 98,
                            "pulseOximetryPercent": 98,
                            "temperatureC": 36,
                            "preExistingConditions": "Nenhuma",
                            "dailyMedications": "Nenhuma",
                            "allergies": "Nenhuma",
                            "undergoingTreatment": "Não",
                            "lastMealTime": "08:00",
                            "pregnant": "no",
                            "otherInformation": "Paciente orientado e colaborativo.",
                            "needsHospital": false
                        },
                        {
                            "id": "patient-002",
                            "name": "Maria Souza",
                            "age": 28,
                            "dateOfBirth": "1998-07-21T00:00:00-03:00",
                            "bloodType": "aPositive",
                            "biologicalSex": "female",
                            "documentType": "rg",
                            "documentNumber": "12345678",
                            "ethnicity": "branca",
                            "mainComplaint": "Dor na perna esquerda",
                            "eventSituation": "Vítima encontrada fora do veículo",
                            "pacientLocWhenFound": "Próximo ao veículo",
                            "pacientClothesWhenFound": "Blusa e calça",
                            "riscClassification": "green",
                            "isBleeding": false,
                            "eyeOpening": "espontaneo",
                            "verbalResponse": "oriented",
                            "motorResponse": "obeysCommands",
                            "pupillaryReactivity": "bothReact",
                            "bloodPressureMmHg": 118,
                            "pulsePressureMmHg": 78,
                            "heartRateBpm": 76,
                            "respiratoryRateMrm": 17,
                            "capillaryBloodGlucoseMgDL": 102,
                            "pulseOximetryPercent": 99,
                            "temperatureC": 36,
                            "preExistingConditions": "Nenhuma",
                            "dailyMedications": "Nenhuma",
                            "allergies": "Penicilina",
                            "undergoingTreatment": "Não",
                            "lastMealTime": "09:00",
                            "pregnant": "no",
                            "otherInformation": "Sem outras informações.",
                            "needsHospital": false
                        }
                    ],
                    "conclusionType": "",
                    "hospital": "",
                    "hospitalLocation": ""
                }
                """;

        String payloadAtiva = """
                {
                    "id": "123456",
                    "status": "EM_ATENDIMENTO",
                    "occurrenceType": "ONGOING",
                    "timeOfOccurrence": "2026-09-28T10:30:00-03:00",
                    "address": "Rua Teste, 123 - São Paulo, SP",
                    "numberOfVictims": 2,
                    "emergencyMotive": "Acidente de trânsito",
                    "emergencyNature": "Colisão entre veículos",
                    "observations": "Duas vítimas encontradas no local. Ambas conscientes.",
                    "victims": [
                        {
                            "id": "patient-001",
                            "name": "Pedro Silva",
                            "age": 32,
                            "dateOfBirth": "1994-03-15T00:00:00-03:00",
                            "bloodType": "oPositive",
                            "biologicalSex": "male",
                            "documentType": "cpf",
                            "documentNumber": "12345678900",
                            "ethnicity": "parda",
                            "mainComplaint": "Dor no braço direito",
                            "eventSituation": "Vítima encontrada dentro do veículo",
                            "pacientLocWhenFound": "Banco do motorista",
                            "pacientClothesWhenFound": "Camiseta e calça",
                            "riscClassification": "yellow",
                            "isBleeding": false,
                            "eyeOpening": "espontaneo",
                            "verbalResponse": "oriented",
                            "motorResponse": "obeysCommands",
                            "pupillaryReactivity": "bothReact",
                            "bloodPressureMmHg": 120,
                            "pulsePressureMmHg": 80,
                            "heartRateBpm": 82,
                            "respiratoryRateMrm": 18,
                            "capillaryBloodGlucoseMgDL": 98,
                            "pulseOximetryPercent": 98,
                            "temperatureC": 36,
                            "preExistingConditions": "Nenhuma",
                            "dailyMedications": "Nenhuma",
                            "allergies": "Nenhuma",
                            "undergoingTreatment": "Não",
                            "lastMealTime": "08:00",
                            "pregnant": "no",
                            "otherInformation": "Paciente orientado e colaborativo.",
                            "needsHospital": false
                        },
                        {
                            "id": "patient-002",
                            "name": "Maria Souza",
                            "age": 28,
                            "dateOfBirth": "1998-07-21T00:00:00-03:00",
                            "bloodType": "aPositive",
                            "biologicalSex": "female",
                            "documentType": "rg",
                            "documentNumber": "12345678",
                            "ethnicity": "branca",
                            "mainComplaint": "Dor na perna esquerda",
                            "eventSituation": "Vítima encontrada fora do veículo",
                            "pacientLocWhenFound": "Próximo ao veículo",
                            "pacientClothesWhenFound": "Blusa e calça",
                            "riscClassification": "green",
                            "isBleeding": false,
                            "eyeOpening": "espontaneo",
                            "verbalResponse": "oriented",
                            "motorResponse": "obeysCommands",
                            "pupillaryReactivity": "bothReact",
                            "bloodPressureMmHg": 118,
                            "pulsePressureMmHg": 78,
                            "heartRateBpm": 76,
                            "respiratoryRateMrm": 17,
                            "capillaryBloodGlucoseMgDL": 102,
                            "pulseOximetryPercent": 99,
                            "temperatureC": 36,
                            "preExistingConditions": "Nenhuma",
                            "dailyMedications": "Nenhuma",
                            "allergies": "Penicilina",
                            "undergoingTreatment": "Não",
                            "lastMealTime": "09:00",
                            "pregnant": "no",
                            "otherInformation": "Sem outras informações.",
                            "needsHospital": false
                        }
                    ],
                    "conclusionType": "",
                    "hospital": "",
                    "hospitalLocation": ""
                }
                """;

        String payload = "ativa".equalsIgnoreCase(cenario) ? payloadAtiva : payloadCancelada;
        webSocketHandler.sendToAmbulance(ambulancePlate, payload);
    }
}

