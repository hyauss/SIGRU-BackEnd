# HTTP and WebSocket Communication Architecture

This document maps all **HTTP REST** and **WebSocket** interactions across the three projects in the **SIGRU / Ambulance Monitor** ecosystem:

1. **WebService (`PlataformaInteligenteWebService`)**: Emergency Regulation Center (CRU) built in Flutter Web, divided into three roles:
   - **TARM** (Medical Regulation Assistant Technician - `assistantTechnician`)
   - **MR** (Medical Regulator - `medicalRegulator`)
   - **RO** (Radio Operator - `radioOperator`)
2. **BackEnd (`PlataformaInteligenteBackEnd`)**: REST API + WebSocket Server built with Java / Spring Boot + MongoDB.
3. **MobileApp (`PlataformaInteligenteMobileApp`)**: Flutter mobile application for the first responder crew inside the ambulance (handles emergency response workflows and OBD-II/GPS telemetry).

---

## 1. Architecture Overview (HTTP + WebSocket)

The diagram below illustrates the topology of the HTTP connections and the two WebSocket channels managed by [WebSocketConfig.java](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/config/WebSocketConfig.java#L37-L53):
- **`/ws/cru?token={JWT}`** ([CruWebSocketHandler.java](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/websocket/CruWebSocketHandler.java#L14-L317)): Notifies Web users (filtering by the `tipo` JWT claim: `assistantTechnician`, `medicalRegulator`, `radioOperator`).
- **`/ws/ambulance/{placa}?token={JWT}`** ([AmbulanceWebSocketHandler.java](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/websocket/AmbulanceWebSocketHandler.java#L13-L132)): Notifies a specific ambulance in real time using its license plate (`placa`).

```mermaid
flowchart TB
    subgraph WEB["PlataformaInteligenteWebService (Flutter Web - CRU)"]
        TARM["TARM Role (assistantTechnician)"]
        MR["Medical Regulator Role (medicalRegulator)"]
        RO["Radio Operator Role (radioOperator)"]
        WS_CRU_CLIENT["CruWebSocketService"]
    end

    subgraph BACKEND["PlataformaInteligenteBackEnd (Spring Boot)"]
        AUTH_CTRL["AuthController (/auth)"]
        OCC_CTRL["OccurrenceController (/occurrence)"]
        AMB_CTRL["AmbulanceController (/ambulance)"]
        HOSP_CTRL["HospitalController (/hospitais)"]
        TRACK_CTRL["AmbulanceTrackingController (/ambulanceTracking)"]
        VIC_CTRL["VictimController (/victim)"]

        OCC_SVC["OccurrenceService / AmbulanceService"]

        WS_CRU_SRV["CruWebSocketHandler (/ws/cru)"]
        WS_AMB_SRV["AmbulanceWebSocketHandler (/ws/ambulance/{placa})"]
        DB[("MongoDB")]
    end

    subgraph MOBILE["PlataformaInteligenteMobileApp (Flutter Mobile - Ambulance)"]
        MOB_AUTH["LoginService"]
        MOB_AMB["AmbulanceService"]
        MOB_CRU["CRUService (HTTP + WS)"]
        MOB_OBD["ColetaEenviaDadosService (OBD-II + GPS)"]
    end

    %% Authentication and HTTP Web -> Backend
    TARM & MR & RO -->|"POST /auth/loginCRU"| AUTH_CTRL
    TARM -->|"POST /occurrence, /reservar-id, GET /ativas, /historico, /search"| OCC_CTRL
    MR -->|"GET /medico-regulador, PUT /{id}/regulacao, PUT /conduta/{id}, PATCH /finalizar-atendimento"| OCC_CTRL
    MR -->|"GET /hospitais"| HOSP_CTRL
    RO -->|"GET /occurrence?status=AGUARDANDO_DESPACHO, PUT /{id}/despacho, PATCH /{id}/liberar-ambulancia"| OCC_CTRL
    RO -->|"GET /ambulance"| AMB_CTRL

    %% Authentication and HTTP Mobile -> Backend
    MOB_AUTH -->|"POST /auth/login"| AUTH_CTRL
    MOB_AMB -->|"GET /ambulance/byPlaca/{placa}, PATCH /ambulance/patch"| AMB_CTRL
    MOB_AMB -->|"PATCH /occurrence/passagem-caso"| OCC_CTRL
    MOB_CRU -->|"GET /occurrence/byPlaca/{placa}, PATCH /occurrence/patch, PATCH /{id}/abandonar-cena"| OCC_CTRL
    MOB_OBD -->|"POST /ambulanceTracking"| TRACK_CTRL
    MOB_OBD -.->|"POST /victim"| VIC_CTRL

    %% Backend Internal Services
    OCC_CTRL & AMB_CTRL --> OCC_SVC
    OCC_SVC --> DB
    OCC_SVC -->|"Triggers CRU WS Events"| WS_CRU_SRV
    OCC_SVC -->|"Triggers Payload / Release"| WS_AMB_SRV

    %% WebSocket Connections
    WS_CRU_CLIENT <==>|"WS /ws/cru?token=JWT"| WS_CRU_SRV
    WS_CRU_SRV -.->|"JSON Events by Role"| TARM & MR & RO
    MOB_CRU <==>|"WS /ws/ambulance/{placa}?token=JWT"| WS_AMB_SRV
```

---

## 2. Full Occurrence Lifecycle (Sequence Diagram)

The sequence diagram below details the standard lifecycle of a medical emergency, showing how each **HTTP** call made by a client triggers **WebSocket** notifications to the other connected clients.

```mermaid
sequenceDiagram
    autonumber
    actor TARM as Web: TARM
    actor MR as Web: Medical Regulator
    actor RO as Web: Radio Operator
    participant BE as BackEnd (Spring Boot)
    actor AMB as Mobile: Ambulance

    Note over TARM, AMB: 1. Authentication and Opening WebSocket Channels
    TARM->>BE: POST /auth/loginCRU (email, password)
    BE-->>TARM: 200 OK (JWT: assistantTechnician)
    TARM->>BE: WS Connect /ws/cru?token=JWT

    MR->>BE: POST /auth/loginCRU (email, password)
    BE-->>MR: 200 OK (JWT: medicalRegulator)
    MR->>BE: WS Connect /ws/cru?token=JWT

    RO->>BE: POST /auth/loginCRU (email, password)
    BE-->>RO: 200 OK (JWT: radioOperator)
    RO->>BE: WS Connect /ws/cru?token=JWT

    AMB->>BE: POST /auth/login (CPF, password, licensePlate)
    BE-->>AMB: 200 OK (JWT: firstResponder + ambulancePlate)
    AMB->>BE: GET /ambulance/byPlaca/{placa}
    AMB->>BE: GET /occurrence/byPlaca/{placa}
    AMB->>BE: WS Connect /ws/ambulance/{placa}?token=JWT

    Note over TARM, BE: 2. Emergency Registration by TARM
    TARM->>BE: POST /occurrence/reservar-id
    BE-->>TARM: { id, numeroEmergencia }
    TARM->>BE: POST /occurrence (NovaOcorrenciaTarmDTO - ATENDIMENTO)
    BE-->>TARM: 200 OK (Status: EM_REGULACAO)
    BE--)MR: WS /ws/cru -> {"tipo": "ATUALIZAR_EMERGENCIAS_MR", "ocorrenciaId": id}
    MR->>BE: GET /occurrence/medico-regulador

    Note over MR, RO: 3. Medical Regulation (MR requests Ambulance)
    MR->>BE: GET /occurrence/{id}
    MR->>BE: PUT /occurrence/{id}/regulacao (gravidade, precisaAmbulancia=true, tipoAmbulancia)
    BE-->>MR: 200 OK (Status: AGUARDANDO_DESPACHO)
    BE--)RO: WS /ws/cru -> {"tipo": "ATUALIZAR_PAINEL_RO", "ocorrenciaId": id}
    BE--)TARM: WS /ws/cru -> {"tipo": "ATUALIZAR_EMERGENCIAS_TARM", "status": "AGUARDANDO_DESPACHO"}
    RO->>BE: GET /occurrence?status=AGUARDANDO_DESPACHO
    RO->>BE: GET /ambulance

    Note over RO, AMB: 4. Ambulance Assignment / Dispatch by RO
    RO->>BE: PUT /occurrence/{id}/despacho (ambulanciaId: placa)
    BE-->>RO: 200 OK (Status: EM_ATENDIMENTO)
    BE--)AMB: WS /ws/ambulance/{placa} -> Full Occurrence JSON (occurrenceType: "NEW")
    BE--)TARM: WS /ws/cru -> {"tipo": "ATUALIZAR_EMERGENCIAS_TARM", "status": "EM_ATENDIMENTO"}
    BE--)MR: WS /ws/cru -> {"tipo": "ATUALIZAR_EMERGENCIAS_MR", "status": "EM_ATENDIMENTO"}

    Note over AMB, RO: 5. En Route and On-Scene Triage (Mobile)
    AMB->>BE: PATCH /ambulance/patch (status: "inRoute", occurrenceId)
    BE--)RO: WS /ws/cru -> {"tipo": "ATUALIZAR_PAINEL_RO"}
    AMB->>BE: PATCH /ambulance/patch (status: "triage")
    BE--)RO: WS /ws/cru -> {"tipo": "ATUALIZAR_PAINEL_RO"}
    AMB->>BE: PATCH /occurrence/patch (victims: [...], triageCompleted: true)
    BE-->>AMB: 200 OK
    BE--)MR: WS /ws/cru -> {"tipo": "TRIAGEM_CONCLUIDA", "ocorrenciaId": id, "triageCompleted": true}
    AMB->>BE: PATCH /ambulance/patch (status: "awaitingMedicalReguladtor")
    BE--)RO: WS /ws/cru -> {"tipo": "ATUALIZAR_PAINEL_RO"}

    Note over MR, AMB: 6. Care Plan Definition by Medical Regulator
    MR->>BE: GET /occurrence/{id} & GET /hospitais
    MR->>BE: PUT /occurrence/conduta/{id} (conclusionType, hospital, pacientesParaTransporte)
    BE-->>MR: 200 OK
    BE--)AMB: WS /ws/ambulance/{placa} -> Updated Occurrence JSON (with care plan and hospital)

    Note over AMB, RO: 7. Hospital Transport and Case Handover
    AMB->>BE: PATCH /ambulance/patch (status: "inHospitalRoute")
    Note right of BE: Syncs Occurrence -> EM_TRANSPORTE
    BE--)RO: WS /ws/cru -> {"tipo": "ATUALIZAR_PAINEL_RO"}
    AMB->>BE: PATCH /ambulance/patch (status: "awaitinHospitalBed" / "caseHandover")
    Note right of BE: Syncs Occurrence -> NO_HOSPITAL
    BE--)RO: WS /ws/cru -> {"tipo": "ATUALIZAR_PAINEL_RO"}
    AMB->>BE: PATCH /occurrence/passagem-caso
    AMB->>BE: PATCH /ambulance/patch (status: "awaitingRadioOperator")
    BE--)RO: WS /ws/cru -> {"tipo": "AGUARDANDO_LIBERACAO_RO", "placaAmbulancia": placa}
    BE--)RO: WS /ws/cru -> {"tipo": "ATUALIZAR_PAINEL_RO"}

    Note over RO, MR: 8. Ambulance Release (RO) and Completion (MR)
    RO->>BE: PATCH /occurrence/{id}/liberar-ambulancia
    BE-->>RO: 200 OK (Occurrence: AGUARDANDO_FINALIZACAO | Ambulance: replenishingMaterials)
    BE--)TARM: WS /ws/cru -> {"tipo": "ATUALIZAR_EMERGENCIAS_TARM", "status": "AGUARDANDO_FINALIZACAO"}
    BE--)MR: WS /ws/cru -> {"tipo": "AGUARDANDO_FINALIZACAO_MR", "ocorrenciaId": id}
    BE--)AMB: WS /ws/ambulance/{placa} -> {"tipo": "AMBULANCIA_LIBERADA_RO", "statusAmbulancia": "replenishingMaterials"}

    AMB->>BE: PATCH /ambulance/patch (status: "available")
    BE--)RO: WS /ws/cru -> {"tipo": "ATUALIZAR_PAINEL_RO"}

    MR->>BE: PATCH /occurrence/{id}/finalizar-atendimento
    BE-->>MR: 200 OK (Status: ATENDIMENTO_REALIZADO)
    BE--)TARM: WS /ws/cru -> {"tipo": "EMERGENCIA_FINALIZADA", "ocorrenciaId": id}
    BE--)RO: WS /ws/cru -> {"tipo": "EMERGENCIA_FINALIZADA", "ocorrenciaId": id}
```

---

## 3. Alternative and Exception Flows (Follow-up, Cancellation, Risk, and Scene Abandonment)

In addition to the main flow, the system handles critical exception events that trigger modal alerts or badges via WebSocket:

```mermaid
sequenceDiagram
    autonumber
    actor TARM as Web: TARM
    actor MR as Web: Medical Regulator
    actor RO as Web: Radio Operator
    participant BE as BackEnd (Spring Boot)
    actor AMB as Mobile: Ambulance

    rect rgb(240, 248, 255)
    Note over TARM, RO: Scenario A: TARM registers a FOLLOW-UP CALL (COBRANÇA) on an active occurrence
    TARM->>BE: POST /occurrence (tipoLigacao: "COBRANÇA", ocorrenciaAssociadaId)
    BE-->>TARM: 200 OK (Original marked with hasCobranca = true)
    BE--)MR: WS /ws/cru -> {"tipo": "ATUALIZAR_EMERGENCIAS_MR", "hasCobranca": true}
    BE--)RO: WS /ws/cru -> {"tipo": "ATUALIZAR_PAINEL_RO", "hasCobranca": true}
    end

    rect rgb(255, 245, 238)
    Note over TARM, RO: Scenario B: TARM registers CALLER CANCELLATION (DESISTÊNCIA)
    TARM->>BE: POST /occurrence (tipoLigacao: "DESISTÊNCIA", ocorrenciaAssociadaId, motivoDesistencia)
    BE-->>TARM: 200 OK (Original changes status to DESISTENCIA)
    BE--)MR: WS /ws/cru -> {"tipo": "DESISTENCIA", "ocorrenciaOriginalId", "motivoCancelamento"}
    BE--)RO: WS /ws/cru -> {"tipo": "DESISTENCIA", "ocorrenciaOriginalId", "motivoCancelamento"}
    end

    rect rgb(255, 240, 245)
    Note over AMB, MR: Scenario C: Ambulance reports ON-SCENE RISK / Inability
    AMB->>BE: PATCH /occurrence/patch (inability: "risk report")
    Note right of BE: Occurrence -> RISCO_RELATADO<br/>Ambulance -> available (unlinked)
    BE-->>AMB: 200 OK
    BE--)MR: WS /ws/cru -> {"tipo": "RISCO_RELATADO", "ocorrenciaId", "relato"}
    BE--)RO: WS /ws/cru -> {"tipo": "RISCO_RELATADO", "ocorrenciaId", "relato"}
    MR->>BE: PATCH /occurrence/{id}/risco-relatado/finalizar (orgaoAcionado, retornoOrgao)
    BE-->>MR: 200 OK (Status: ATENDIDO_POR_OUTRO_ORGAO)
    end

    rect rgb(245, 255, 250)
    Note over AMB, TARM: Scenario D: Victim ABANDONS THE SCENE during care
    AMB->>BE: PATCH /occurrence/{id}/abandonar-cena (descricao)
    Note right of BE: Occurrence -> ABANDONO_CENA<br/>Ambulance -> available (unlinked)
    BE-->>AMB: 200 OK
    BE--)TARM: WS /ws/cru -> {"tipo": "ABANDONO_CENA", "ocorrenciaId", "motivoAbandono"}
    BE--)MR: WS /ws/cru -> {"tipo": "ABANDONO_CENA", "ocorrenciaId", "motivoAbandono"}
    BE--)RO: WS /ws/cru -> {"tipo": "ABANDONO_CENA", "ocorrenciaId", "motivoAbandono"}
    BE--)RO: WS /ws/cru -> {"tipo": "ATUALIZAR_PAINEL_RO"}
    end
```

---

## 4. Detailed HTTP Endpoint Mapping

### 4.1. Calls made by `PlataformaInteligenteWebService` (CRU)

| Role | HTTP Method & Route | Service in WebService | Controller in BackEnd | WebSocket Side Effect |
| :--- | :--- | :--- | :--- | :--- |
| **All** | `POST /auth/loginCRU` | [LoginService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteWebService/plataforma_inteligente_webservice/lib/Features/Login/Service/LoginService.dart#L8-L35) | [`AuthController.loginCRU`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/controller/AuthController.java#L106-L137) | — |
| **TARM** | `POST /occurrence/reservar-id` | [NovaEmergenciaTarmService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteWebService/plataforma_inteligente_webservice/lib/Features/NovaEmergenciaTarm/NovaEmergenciaTarmService.dart#L144-L169) | [`OccurrenceController.reservarId`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/controller/OccurrenceController.java#L224-L229) | — |
| **TARM** | `DELETE /occurrence/reservar-id/{id}` | [NovaEmergenciaTarmService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteWebService/plataforma_inteligente_webservice/lib/Features/NovaEmergenciaTarm/NovaEmergenciaTarmService.dart#L171-L190) | [`OccurrenceController.descartarId`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/controller/OccurrenceController.java#L283-L293) | — |
| **TARM** | `POST /occurrence` | [NovaEmergenciaTarmService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteWebService/plataforma_inteligente_webservice/lib/Features/NovaEmergenciaTarm/NovaEmergenciaTarmService.dart#L7-L53) | [`OccurrenceController.criar`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/controller/OccurrenceController.java#L46-L50) | Sends `ATUALIZAR_EMERGENCIAS_MR` (if new emergency/follow-up), `ATUALIZAR_PAINEL_RO` (if follow-up), or `DESISTENCIA` (MR and RO) |
| **TARM** | `GET /occurrence/search?tipo=&query=` | [NovaEmergenciaTarmService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteWebService/plataforma_inteligente_webservice/lib/Features/NovaEmergenciaTarm/NovaEmergenciaTarmService.dart#L112-L142) | [`OccurrenceController.buscar`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/controller/OccurrenceController.java#L72-L77) | — |
| **TARM / RO** | `GET /occurrence/ativas` | [ActiveEmergencieService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteWebService/plataforma_inteligente_webservice/lib/Features/EmergenciasAtivas/ActiveEmergencieService.dart#L10-L50) / [PainelPrincipalService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteWebService/plataforma_inteligente_webservice/lib/Features/RadioOperador/PainelPrincipal/PainelPrincipalService.dart#L42-L89) | [`OccurrenceController.listarAtivas`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/controller/OccurrenceController.java#L57-L60) | — |
| **TARM / MR** | `GET /occurrence/historico` | [HistoricoEmergencieService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteWebService/plataforma_inteligente_webservice/lib/Features/HistoricoEmergencias/HistoricoEmergencieService.dart#L9-L116) / [MedicoReguladorEmergencieService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteWebService/plataforma_inteligente_webservice/lib/Features/MedicoReguladorEmergencias/MedicoReguladorEmergencieService.dart#L86-L178) | [`OccurrenceController.listarHistorico`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/controller/OccurrenceController.java#L62-L65) | — |
| **All** | `GET /occurrence/{id}` | [SelectedEmergencyService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteWebService/plataforma_inteligente_webservice/lib/Features/SelectedEmergency/SelectedEmergencyService.dart#L9-L30) / [EmpenharService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteWebService/plataforma_inteligente_webservice/lib/Features/RadioOperador/Empenhar/EmpenharService.dart#L10-L31) | [`OccurrenceController.buscarPorId`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/controller/OccurrenceController.java#L79-L82) | — |
| **All** | `GET /occurrence/{id}/cobrancas` | [SelectedEmergencyService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteWebService/plataforma_inteligente_webservice/lib/Features/SelectedEmergency/SelectedEmergencyService.dart#L32-L62) | [`OccurrenceController.listarCobrancas`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/controller/OccurrenceController.java#L122-L129) | — |
| **All** | `GET /occurrence/{id}/desistencia` | [SelectedEmergencyService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteWebService/plataforma_inteligente_webservice/lib/Features/SelectedEmergency/SelectedEmergencyService.dart#L65-L99) | [`OccurrenceController.buscarDesistencia`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/controller/OccurrenceController.java#L131-L138) | — |
| **MR** | `GET /occurrence/medico-regulador` | [MedicoReguladorEmergencieService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteWebService/plataforma_inteligente_webservice/lib/Features/MedicoReguladorEmergencias/MedicoReguladorEmergencieService.dart#L13-L83) | [`OccurrenceController.listarParaRegulacaoMedica`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/controller/OccurrenceController.java#L67-L70) | — |
| **MR** | `PUT /occurrence/{id}/regulacao` | [RegularEmergenciaMrService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteWebService/plataforma_inteligente_webservice/lib/Features/MedicoReguladorEmergencias/RegularEmergenciaMr/RegularEmergenciaMrService.dart#L17-L47) | [`OccurrenceController.atualizarRegulacao`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/controller/OccurrenceController.java#L84-L92) | Sends `ATUALIZAR_PAINEL_RO` (RO) and `ATUALIZAR_EMERGENCIAS_TARM` (TARM) |
| **MR** | `PUT /occurrence/{id}/cancelamento-mr` | [RegularEmergenciaMrService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteWebService/plataforma_inteligente_webservice/lib/Features/MedicoReguladorEmergencias/RegularEmergenciaMr/RegularEmergenciaMrService.dart#L49-L81) / [DefinirCondutaMrService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteWebService/plataforma_inteligente_webservice/lib/Features/MedicoReguladorEmergencias/DefinirCondutaMr/DefinirCondutaMrService.dart#L56-L88) | [`OccurrenceController.cancelarPeloMr`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/controller/OccurrenceController.java#L264-L281) | Sends `ATUALIZAR_EMERGENCIAS_TARM` (TARM) |
| **MR** | `GET /hospitais` | [DefinirCondutaMrService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteWebService/plataforma_inteligente_webservice/lib/Features/MedicoReguladorEmergencias/DefinirCondutaMr/DefinirCondutaMrService.dart#L90-L115) | [`HospitalController.listar`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/controller/HospitalController.java#L22-L25) | — |
| **MR** | `PUT /occurrence/conduta/{id}` | [DefinirCondutaMrService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteWebService/plataforma_inteligente_webservice/lib/Features/MedicoReguladorEmergencias/DefinirCondutaMr/DefinirCondutaMrService.dart#L18-L54) | [`OccurrenceController.atualizarConduta`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/controller/OccurrenceController.java#L94-L99) | Sends `Occurrence` JSON via `/ws/ambulance/{placa}` to the ambulance |
| **MR** | `PATCH /occurrence/{id}/risco-relatado/finalizar` | [MedicoReguladorEmergencieService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteWebService/plataforma_inteligente_webservice/lib/Features/MedicoReguladorEmergencias/MedicoReguladorEmergencieService.dart#L181-L210) | [`OccurrenceController.finalizarRiscoRelatado`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/controller/OccurrenceController.java#L207-L222) | — |
| **MR** | `PATCH /occurrence/{id}/finalizar-atendimento` | [MedicoReguladorEmergencieService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteWebService/plataforma_inteligente_webservice/lib/Features/MedicoReguladorEmergencias/MedicoReguladorEmergencieService.dart#L213-L234) | [`OccurrenceController.finalizarAtendimentoPeloMr`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/controller/OccurrenceController.java#L314-L324) | Sends `EMERGENCIA_FINALIZADA` (TARM and RO) |
| **RO** | `GET /occurrence?status=AGUARDANDO_DESPACHO` | [PainelPrincipalService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteWebService/plataforma_inteligente_webservice/lib/Features/RadioOperador/PainelPrincipal/PainelPrincipalService.dart#L15-L40) | [`OccurrenceController.listar`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/controller/OccurrenceController.java#L52-L55) | — |
| **RO** | `GET /ambulance` | [AmbulanciaService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteWebService/plataforma_inteligente_webservice/lib/Features/RadioOperador/AmbulanciaService.dart#L10-L35) | [`AmbulanceController.getAllAmbulances`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/controller/AmbulanceController.java#L46-L49) | — |
| **RO** | `PUT /occurrence/{id}/despacho` | [PainelPrincipalService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteWebService/plataforma_inteligente_webservice/lib/Features/RadioOperador/PainelPrincipal/PainelPrincipalService.dart#L118-L152) | [`OccurrenceController.despachar`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/controller/OccurrenceController.java#L101-L106) | Sends `Occurrence` JSON via `/ws/ambulance/{placa}`, `ATUALIZAR_EMERGENCIAS_TARM`, and `ATUALIZAR_EMERGENCIAS_MR` |
| **RO** | `PATCH /occurrence/{id}/liberar-ambulancia` | [PainelPrincipalService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteWebService/plataforma_inteligente_webservice/lib/Features/RadioOperador/PainelPrincipal/PainelPrincipalService.dart#L95-L116) | [`OccurrenceController.liberarAmbulanciaPeloRo`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/controller/OccurrenceController.java#L298-L308) | Sends `AMBULANCIA_LIBERADA_RO` via `/ws/ambulance/{placa}`, `AGUARDANDO_FINALIZACAO_MR` (MR), and `ATUALIZAR_EMERGENCIAS_TARM` (TARM) |

---

### 4.2. Calls made by `PlataformaInteligenteMobileApp` (Ambulance)

| HTTP Method & Route | Service in MobileApp | Controller in BackEnd | WebSocket Side Effect |
| :--- | :--- | :--- | :--- |
| `POST /auth/login` | [LoginService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteMobileApp/ambulance_monitor_app/lib/service/LoginService.dart#L8-L36) | [`AuthController.login`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/controller/AuthController.java#L54-L104) | — |
| `GET /ambulance/byPlaca/{placa}` | [AmbulanceService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteMobileApp/ambulance_monitor_app/lib/service/AmbulanceService.dart#L19-L55) | [`AmbulanceController.getAmbulaceByPlaca`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/controller/AmbulanceController.java#L36-L39) | — |
| `PATCH /ambulance/patch` | [AmbulanceService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteMobileApp/ambulance_monitor_app/lib/service/AmbulanceService.dart#L57-L88) | [`AmbulanceController.patch`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/controller/AmbulanceController.java#L82-L95) | Syncs the linked `Occurrence` status; sends `ATUALIZAR_PAINEL_RO` (whenever ambulance status changes) and `AGUARDANDO_LIBERACAO_RO` (when `status == awaitingRadioOperator`) |
| `GET /occurrence/byPlaca/{placa}` | [CRUService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteMobileApp/ambulance_monitor_app/lib/service/CRUService.dart#L57-L88) | [`OccurrenceController.getByPlaca`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/controller/OccurrenceController.java#L110-L113) | — |
| `PATCH /occurrence/patch` | [CRUService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteMobileApp/ambulance_monitor_app/lib/service/CRUService.dart#L98-L214) (`reportInability`, `updatePatients`, `cancelarOcorrencia`, `completeTriage`) | [`OccurrenceController.patch`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/controller/OccurrenceController.java#L140-L152) | Sends `RISCO_RELATADO` (MR and RO, if `inability` is sent) or `TRIAGEM_CONCLUIDA` (MR, if `triageCompleted == true`) |
| `PATCH /occurrence/passagem-caso` | [AmbulanceService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteMobileApp/ambulance_monitor_app/lib/service/AmbulanceService.dart#L90-L107) | [`OccurrenceController.finalizarPassagemCaso`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/controller/OccurrenceController.java#L160-L196) | — |
| `PATCH /occurrence/{id}/abandonar-cena` | [CRUService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteMobileApp/ambulance_monitor_app/lib/service/CRUService.dart#L220-L257) | [`OccurrenceController.abandonarCena`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/controller/OccurrenceController.java#L336-L349) | Sends `ABANDONO_CENA` (TARM, MR, and RO) and `ATUALIZAR_PAINEL_RO` (RO) |
| `POST /ambulanceTracking` | [ColetaEenviaDadosService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteMobileApp/ambulance_monitor_app/lib/service/ColetaEenviaDadosService.dart#L12-L85) | [`AmbulanceTrackingController.addAmbulanceTracking`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/controller/AmbulanceTrackingController.java#L23-L26) | — (Updates ambulance OBD-II telemetry and GPS coordinates in the database) |
| `POST /victim` | [VitimaService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteMobileApp/ambulance_monitor_app/lib/service/VitimaService.dart#L8-L86) | [`VictimController.addVictim`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/controller/VictimController.java#L42-L45) | — (Legacy victim registration flow) |

---

## 5. WebSocket Event Catalog

### 5.1. Channel `/ws/cru` (`BackEnd` $\rightarrow$ `WebService`)
Managed by [`CruWebSocketHandler`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/websocket/CruWebSocketHandler.java#L14-L317) on the BackEnd and consumed by [`CruWebSocketService`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteWebService/plataforma_inteligente_webservice/lib/DesingSystem/Core/CruWebSocketService.dart#L9-L119) on the WebService:

| JSON Event `tipo` | Recipients (`tipo` in JWT) | When Triggered | Callback in `CruWebSocketService` |
| :--- | :--- | :--- | :--- |
| `ATUALIZAR_EMERGENCIAS_MR` | `medicalRegulator` | New emergency created by TARM (`EM_REGULACAO`), follow-up call registered, or ambulance dispatched by RO | `onAtualizarEmergenciasMr` |
| `ATUALIZAR_EMERGENCIAS_TARM` | `assistantTechnician` | Regulation completed by MR, cancellation by MR, dispatch by RO, or ambulance release by RO | `onAtualizarEmergenciasTarm` |
| `ATUALIZAR_PAINEL_RO` | `radioOperator` | MR requests ambulance, follow-up call registered, ambulance status change (`PATCH /ambulance/patch`), or scene abandonment | `onAtualizarPainelRo` |
| `DESISTENCIA` | `medicalRegulator`, `radioOperator` | TARM registers a caller cancellation linked to an active occurrence | `onDesistencia` |
| `TRIAGEM_CONCLUIDA` | `medicalRegulator` | Ambulance completes patient triage (`triageCompleted: true`) | `onTriagemConcluida` |
| `RISCO_RELATADO` | `medicalRegulator`, `radioOperator` | Ambulance submits an on-scene risk/inability report (`inability`) | `onRiscoRelatado` |
| `AGUARDANDO_LIBERACAO_RO` | `radioOperator` | Ambulance completes care/case handover and changes status to `awaitingRadioOperator` | `onAguardandoLiberacaoRo` |
| `AGUARDANDO_FINALIZACAO_MR` | `medicalRegulator` | RO releases the ambulance (`PATCH /occurrence/{id}/liberar-ambulancia`) | `onAguardandoFinalizacaoMr` |
| `EMERGENCIA_FINALIZADA` | `assistantTechnician`, `radioOperator` | MR finalizes the occurrence (`PATCH /occurrence/{id}/finalizar-atendimento`) | `onEmergenciaFinalizada` |
| `ABANDONO_CENA` | `assistantTechnician`, `medicalRegulator`, `radioOperator` | Ambulance reports scene abandonment by the victim (`PATCH /occurrence/{id}/abandonar-cena`) | `onAbandonoCena` |

### 5.2. Channel `/ws/ambulance/{placa}` (`BackEnd` $\rightarrow$ `MobileApp`)
Managed by [`AmbulanceWebSocketHandler`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/websocket/AmbulanceWebSocketHandler.java#L13-L132) on the BackEnd and consumed by [`CRUService.connect`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteMobileApp/ambulance_monitor_app/lib/service/CRUService.dart#L18-L55) on the MobileApp:

| Sent Payload | When Triggered | How MobileApp Handles It |
| :--- | :--- | :--- |
| **Full `Occurrence` Object (JSON)** | 1. RO dispatches the ambulance (`PUT /occurrence/{id}/despacho`)<br/>2. MR defines the care plan and hospital (`PUT /occurrence/conduta/{id}`)<br/>3. Test endpoint (`GET /ambulance/teste/{ambulancePlate}`) | Parses via [`OccurrenceModel.fromJson`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteMobileApp/ambulance_monitor_app/lib/service/CRUService.dart#L51) and emits onto `Stream<OccurrenceModel>` to update the ambulance screen |
| `{"tipo": "AMBULANCIA_LIBERADA_RO", "ocorrenciaId": "...", "statusAmbulancia": "replenishingMaterials"}` | RO confirms ambulance release (`PATCH /occurrence/{id}/liberar-ambulancia`) | Intercepts `json['tipo'] == 'AMBULANCIA_LIBERADA_RO'` and triggers the [`onAmbulanceReleased`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteMobileApp/ambulance_monitor_app/lib/service/CRUService.dart#L46-L49) callback, navigating the app to the materials replenishment screen |
