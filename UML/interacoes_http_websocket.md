# Arquitetura de Comunicação HTTP e WebSocket

Este documento mapeia todas as interações **HTTP REST** e **WebSocket** entre os três projetos do ecossistema **SIGRU / Ambulance Monitor**:

1. **WebService (`PlataformaInteligenteWebService`)**: Central de Regulação de Urgências (CRU) em Flutter Web, dividida em três perfis:
   - **TARM** (Técnico Auxiliar de Regulação Médica)
   - **MR** (Médico Regulador)
   - **RO** (Rádio Operador)
2. **BackEnd (`PlataformaInteligenteBackEnd`)**: API REST + Servidor WebSocket em Java / Spring Boot + MongoDB.
3. **MobileApp (`PlataformaInteligenteMobileApp`)**: Aplicativo Flutter da equipe de socorristas na ambulância (integração com atendimento de ocorrências e telemetria OBD-II/GPS).

---

## 1. Visão Geral da Arquitetura (HTTP + WebSocket)

O diagrama abaixo apresenta a topologia das conexões HTTP e os dois canais WebSocket gerenciados pelo [WebSocketConfig.java](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/config/WebSocketConfig.java#L37-L53):
- **`/ws/cru?token={JWT}`** ([CruWebSocketHandler.java](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/websocket/CruWebSocketHandler.java#L14-L317)): Notifica usuários da Web (filtrando por claim `tipo`: `assistantTechnician`, `medicalRegulator`, `radioOperator`).
- **`/ws/ambulance/{placa}?token={JWT}`** ([AmbulanceWebSocketHandler.java](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/websocket/AmbulanceWebSocketHandler.java#L13-L132)): Notifica em tempo real uma ambulância específica pela placa.

```mermaid
flowchart TB
    subgraph WEB["PlataformaInteligenteWebService (Flutter Web - CRU)"]
        TARM["Perfil TARM (assistantTechnician)"]
        MR["Perfil Médico Regulador (medicalRegulator)"]
        RO["Perfil Rádio Operador (radioOperator)"]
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

    subgraph MOBILE["PlataformaInteligenteMobileApp (Flutter Mobile - Ambulância)"]
        MOB_AUTH["LoginService"]
        MOB_AMB["AmbulanceService"]
        MOB_CRU["CRUService (HTTP + WS)"]
        MOB_OBD["ColetaEenviaDadosService (OBD-II + GPS)"]
    end

    %% Autenticação e HTTP Web -> Backend
    TARM & MR & RO -->|"POST /auth/loginCRU"| AUTH_CTRL
    TARM -->|"POST /occurrence, /reservar-id, GET /ativas, /historico, /search"| OCC_CTRL
    MR -->|"GET /medico-regulador, PUT /{id}/regulacao, PUT /conduta/{id}, PATCH /finalizar-atendimento"| OCC_CTRL
    MR -->|"GET /hospitais"| HOSP_CTRL
    RO -->|"GET /occurrence?status=AGUARDANDO_DESPACHO, PUT /{id}/despacho, PATCH /{id}/liberar-ambulancia"| OCC_CTRL
    RO -->|"GET /ambulance"| AMB_CTRL

    %% Autenticação e HTTP Mobile -> Backend
    MOB_AUTH -->|"POST /auth/login"| AUTH_CTRL
    MOB_AMB -->|"GET /ambulance/byPlaca/{placa}, PATCH /ambulance/patch"| AMB_CTRL
    MOB_AMB -->|"PATCH /occurrence/passagem-caso"| OCC_CTRL
    MOB_CRU -->|"GET /occurrence/byPlaca/{placa}, PATCH /occurrence/patch, PATCH /{id}/abandonar-cena"| OCC_CTRL
    MOB_OBD -->|"POST /ambulanceTracking"| TRACK_CTRL
    MOB_OBD -.->|"POST /victim"| VIC_CTRL

    %% Serviços Internos Backend
    OCC_CTRL & AMB_CTRL --> OCC_SVC
    OCC_SVC --> DB
    OCC_SVC -->|"Dispara Eventos WS CRU"| WS_CRU_SRV
    OCC_SVC -->|"Dispara Payload / Liberação"| WS_AMB_SRV

    %% Conexões WebSocket
    WS_CRU_CLIENT <==>|"WS /ws/cru?token=JWT"| WS_CRU_SRV
    WS_CRU_SRV -.->|"Eventos JSON por Role"| TARM & MR & RO
    MOB_CRU <==>|"WS /ws/ambulance/{placa}?token=JWT"| WS_AMB_SRV
```

---

## 2. Fluxo Completo de uma Ocorrência (Diagrama de Sequência)

O diagrama de sequência abaixo detalha o ciclo de vida padrão de uma emergência médica, mostrando como cada chamada **HTTP** feita por um cliente desencadeia notificações **WebSocket** para os demais clientes conectados.

```mermaid
sequenceDiagram
    autonumber
    actor TARM as Web: TARM
    actor MR as Web: Médico Regulador
    actor RO as Web: Rádio Operador
    participant BE as BackEnd (Spring Boot)
    actor AMB as Mobile: Ambulância

    Note over TARM, AMB: 1. Autenticação e Abertura dos Canais WebSocket
    TARM->>BE: POST /auth/loginCRU (email, senha)
    BE-->>TARM: 200 OK (JWT: assistantTechnician)
    TARM->>BE: WS Connect /ws/cru?token=JWT

    MR->>BE: POST /auth/loginCRU (email, senha)
    BE-->>MR: 200 OK (JWT: medicalRegulator)
    MR->>BE: WS Connect /ws/cru?token=JWT

    RO->>BE: POST /auth/loginCRU (email, senha)
    BE-->>RO: 200 OK (JWT: radioOperator)
    RO->>BE: WS Connect /ws/cru?token=JWT

    AMB->>BE: POST /auth/login (CPF, senha, placa)
    BE-->>AMB: 200 OK (JWT: firstResponder + ambulancePlate)
    AMB->>BE: GET /ambulance/byPlaca/{placa}
    AMB->>BE: GET /occurrence/byPlaca/{placa}
    AMB->>BE: WS Connect /ws/ambulance/{placa}?token=JWT

    Note over TARM, BE: 2. Abertura da Emergência pelo TARM
    TARM->>BE: POST /occurrence/reservar-id
    BE-->>TARM: { id, numeroEmergencia }
    TARM->>BE: POST /occurrence (NovaOcorrenciaTarmDTO - ATENDIMENTO)
    BE-->>TARM: 200 OK (Status: EM_REGULACAO)
    BE--)MR: WS /ws/cru -> {"tipo": "ATUALIZAR_EMERGENCIAS_MR", "ocorrenciaId": id}
    MR->>BE: GET /occurrence/medico-regulador

    Note over MR, RO: 3. Regulação Médica (MR solicita Ambulância)
    MR->>BE: GET /occurrence/{id}
    MR->>BE: PUT /occurrence/{id}/regulacao (gravidade, precisaAmbulancia=true, tipoAmbulancia)
    BE-->>MR: 200 OK (Status: AGUARDANDO_DESPACHO)
    BE--)RO: WS /ws/cru -> {"tipo": "ATUALIZAR_PAINEL_RO", "ocorrenciaId": id}
    BE--)TARM: WS /ws/cru -> {"tipo": "ATUALIZAR_EMERGENCIAS_TARM", "status": "AGUARDANDO_DESPACHO"}
    RO->>BE: GET /occurrence?status=AGUARDANDO_DESPACHO
    RO->>BE: GET /ambulance

    Note over RO, AMB: 4. Empenho / Despacho da Ambulância pelo RO
    RO->>BE: PUT /occurrence/{id}/despacho (ambulanciaId: placa)
    BE-->>RO: 200 OK (Status: EM_ATENDIMENTO)
    BE--)AMB: WS /ws/ambulance/{placa} -> Occurrence JSON completa (occurrenceType: "NEW")
    BE--)TARM: WS /ws/cru -> {"tipo": "ATUALIZAR_EMERGENCIAS_TARM", "status": "EM_ATENDIMENTO"}
    BE--)MR: WS /ws/cru -> {"tipo": "ATUALIZAR_EMERGENCIAS_MR", "status": "EM_ATENDIMENTO"}

    Note over AMB, RO: 5. Deslocamento e Triagem no Local (Mobile)
    AMB->>BE: PATCH /ambulance/patch (status: "inRoute", occurrenceId)
    BE--)RO: WS /ws/cru -> {"tipo": "ATUALIZAR_PAINEL_RO"}
    AMB->>BE: PATCH /ambulance/patch (status: "triage")
    BE--)RO: WS /ws/cru -> {"tipo": "ATUALIZAR_PAINEL_RO"}
    AMB->>BE: PATCH /occurrence/patch (victims: [...], triageCompleted: true)
    BE-->>AMB: 200 OK
    BE--)MR: WS /ws/cru -> {"tipo": "TRIAGEM_CONCLUIDA", "ocorrenciaId": id, "triageCompleted": true}
    AMB->>BE: PATCH /ambulance/patch (status: "awaitingMedicalReguladtor")
    BE--)RO: WS /ws/cru -> {"tipo": "ATUALIZAR_PAINEL_RO"}

    Note over MR, AMB: 6. Definição de Conduta pelo Médico Regulador
    MR->>BE: GET /occurrence/{id} & GET /hospitais
    MR->>BE: PUT /occurrence/conduta/{id} (conclusionType, hospital, pacientesParaTransporte)
    BE-->>MR: 200 OK
    BE--)AMB: WS /ws/ambulance/{placa} -> Occurrence JSON atualizada (com conduta e hospital)

    Note over AMB, RO: 7. Transporte ao Hospital e Passagem de Caso
    AMB->>BE: PATCH /ambulance/patch (status: "inHospitalRoute")
    Note right of BE: Sincroniza Occurrence -> EM_TRANSPORTE
    BE--)RO: WS /ws/cru -> {"tipo": "ATUALIZAR_PAINEL_RO"}
    AMB->>BE: PATCH /ambulance/patch (status: "awaitinHospitalBed" / "caseHandover")
    Note right of BE: Sincroniza Occurrence -> NO_HOSPITAL
    BE--)RO: WS /ws/cru -> {"tipo": "ATUALIZAR_PAINEL_RO"}
    AMB->>BE: PATCH /occurrence/passagem-caso
    AMB->>BE: PATCH /ambulance/patch (status: "awaitingRadioOperator")
    BE--)RO: WS /ws/cru -> {"tipo": "AGUARDANDO_LIBERACAO_RO", "placaAmbulancia": placa}
    BE--)RO: WS /ws/cru -> {"tipo": "ATUALIZAR_PAINEL_RO"}

    Note over RO, MR: 8. Liberação da Ambulância (RO) e Finalização (MR)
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

## 3. Fluxos Alternativos e de Exceção (Cobrança, Desistência, Risco e Abandono)

Além do fluxo principal, o sistema possui fluxos de eventos críticos que disparam alertas modais ou badges via WebSocket:

```mermaid
sequenceDiagram
    autonumber
    actor TARM as Web: TARM
    actor MR as Web: Médico Regulador
    actor RO as Web: Rádio Operador
    participant BE as BackEnd (Spring Boot)
    actor AMB as Mobile: Ambulância

    rect rgb(240, 248, 255)
    Note over TARM, RO: Cenário A: TARM registra COBRANÇA de uma ocorrência ativa
    TARM->>BE: POST /occurrence (tipoLigacao: "COBRANÇA", ocorrenciaAssociadaId)
    BE-->>TARM: 200 OK (Original marcada com hasCobranca = true)
    BE--)MR: WS /ws/cru -> {"tipo": "ATUALIZAR_EMERGENCIAS_MR", "hasCobranca": true}
    BE--)RO: WS /ws/cru -> {"tipo": "ATUALIZAR_PAINEL_RO", "hasCobranca": true}
    end

    rect rgb(255, 245, 238)
    Note over TARM, RO: Cenário B: TARM registra DESISTÊNCIA do solicitante
    TARM->>BE: POST /occurrence (tipoLigacao: "DESISTÊNCIA", ocorrenciaAssociadaId, motivoDesistencia)
    BE-->>TARM: 200 OK (Original muda para status DESISTENCIA)
    BE--)MR: WS /ws/cru -> {"tipo": "DESISTENCIA", "ocorrenciaOriginalId", "motivoCancelamento"}
    BE--)RO: WS /ws/cru -> {"tipo": "DESISTENCIA", "ocorrenciaOriginalId", "motivoCancelamento"}
    end

    rect rgb(255, 240, 245)
    Note over AMB, MR: Cenário C: Ambulância relata RISCO / Inabilidade no local
    AMB->>BE: PATCH /occurrence/patch (inability: "relato do risco")
    Note right of BE: Occurrence -> RISCO_RELATADO<br/>Ambulance -> available (desvinculada)
    BE-->>AMB: 200 OK
    BE--)MR: WS /ws/cru -> {"tipo": "RISCO_RELATADO", "ocorrenciaId", "relato"}
    BE--)RO: WS /ws/cru -> {"tipo": "RISCO_RELATADO", "ocorrenciaId", "relato"}
    MR->>BE: PATCH /occurrence/{id}/risco-relatado/finalizar (orgaoAcionado, retornoOrgao)
    BE-->>MR: 200 OK (Status: ATENDIDO_POR_OUTRO_ORGAO)
    end

    rect rgb(245, 255, 250)
    Note over AMB, TARM: Cenário D: Vítima ABANDONA A CENA durante o atendimento
    AMB->>BE: PATCH /occurrence/{id}/abandonar-cena (descricao)
    Note right of BE: Occurrence -> ABANDONO_CENA<br/>Ambulance -> available (desvinculada)
    BE-->>AMB: 200 OK
    BE--)TARM: WS /ws/cru -> {"tipo": "ABANDONO_CENA", "ocorrenciaId", "motivoAbandono"}
    BE--)MR: WS /ws/cru -> {"tipo": "ABANDONO_CENA", "ocorrenciaId", "motivoAbandono"}
    BE--)RO: WS /ws/cru -> {"tipo": "ABANDONO_CENA", "ocorrenciaId", "motivoAbandono"}
    BE--)RO: WS /ws/cru -> {"tipo": "ATUALIZAR_PAINEL_RO"}
    end
```

---

## 4. Mapeamento Detalhado de Endpoints HTTP

### 4.1. Chamadas realizadas pelo `PlataformaInteligenteWebService` (CRU)

| Perfil | Método e Rota HTTP | Serviço no WebService | Controller no BackEnd | Efeito Colateral no WebSocket |
| :--- | :--- | :--- | :--- | :--- |
| **Todos** | `POST /auth/loginCRU` | [LoginService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteWebService/plataforma_inteligente_webservice/lib/Features/Login/Service/LoginService.dart#L8-L35) | [`AuthController.loginCRU`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/controller/AuthController.java#L106-L137) | — |
| **TARM** | `POST /occurrence/reservar-id` | [NovaEmergenciaTarmService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteWebService/plataforma_inteligente_webservice/lib/Features/NovaEmergenciaTarm/NovaEmergenciaTarmService.dart#L144-L169) | [`OccurrenceController.reservarId`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/controller/OccurrenceController.java#L224-L229) | — |
| **TARM** | `DELETE /occurrence/reservar-id/{id}` | [NovaEmergenciaTarmService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteWebService/plataforma_inteligente_webservice/lib/Features/NovaEmergenciaTarm/NovaEmergenciaTarmService.dart#L171-L190) | [`OccurrenceController.descartarId`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/controller/OccurrenceController.java#L283-L293) | — |
| **TARM** | `POST /occurrence` | [NovaEmergenciaTarmService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteWebService/plataforma_inteligente_webservice/lib/Features/NovaEmergenciaTarm/NovaEmergenciaTarmService.dart#L7-L53) | [`OccurrenceController.criar`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/controller/OccurrenceController.java#L46-L50) | Envia `ATUALIZAR_EMERGENCIAS_MR` (se atendimento/cobrança), `ATUALIZAR_PAINEL_RO` (se cobrança) ou `DESISTENCIA` (MR e RO) |
| **TARM** | `GET /occurrence/search?tipo=&query=` | [NovaEmergenciaTarmService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteWebService/plataforma_inteligente_webservice/lib/Features/NovaEmergenciaTarm/NovaEmergenciaTarmService.dart#L112-L142) | [`OccurrenceController.buscar`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/controller/OccurrenceController.java#L72-L77) | — |
| **TARM / RO** | `GET /occurrence/ativas` | [ActiveEmergencieService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteWebService/plataforma_inteligente_webservice/lib/Features/EmergenciasAtivas/ActiveEmergencieService.dart#L10-L50) / [PainelPrincipalService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteWebService/plataforma_inteligente_webservice/lib/Features/RadioOperador/PainelPrincipal/PainelPrincipalService.dart#L42-L89) | [`OccurrenceController.listarAtivas`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/controller/OccurrenceController.java#L57-L60) | — |
| **TARM / MR** | `GET /occurrence/historico` | [HistoricoEmergencieService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteWebService/plataforma_inteligente_webservice/lib/Features/HistoricoEmergencias/HistoricoEmergencieService.dart#L9-L116) / [MedicoReguladorEmergencieService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteWebService/plataforma_inteligente_webservice/lib/Features/MedicoReguladorEmergencias/MedicoReguladorEmergencieService.dart#L86-L178) | [`OccurrenceController.listarHistorico`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/controller/OccurrenceController.java#L62-L65) | — |
| **Todos** | `GET /occurrence/{id}` | [SelectedEmergencyService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteWebService/plataforma_inteligente_webservice/lib/Features/SelectedEmergency/SelectedEmergencyService.dart#L9-L30) / [EmpenharService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteWebService/plataforma_inteligente_webservice/lib/Features/RadioOperador/Empenhar/EmpenharService.dart#L10-L31) | [`OccurrenceController.buscarPorId`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/controller/OccurrenceController.java#L79-L82) | — |
| **Todos** | `GET /occurrence/{id}/cobrancas` | [SelectedEmergencyService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteWebService/plataforma_inteligente_webservice/lib/Features/SelectedEmergency/SelectedEmergencyService.dart#L32-L62) | [`OccurrenceController.listarCobrancas`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/controller/OccurrenceController.java#L122-L129) | — |
| **Todos** | `GET /occurrence/{id}/desistencia` | [SelectedEmergencyService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteWebService/plataforma_inteligente_webservice/lib/Features/SelectedEmergency/SelectedEmergencyService.dart#L65-L99) | [`OccurrenceController.buscarDesistencia`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/controller/OccurrenceController.java#L131-L138) | — |
| **MR** | `GET /occurrence/medico-regulador` | [MedicoReguladorEmergencieService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteWebService/plataforma_inteligente_webservice/lib/Features/MedicoReguladorEmergencias/MedicoReguladorEmergencieService.dart#L13-L83) | [`OccurrenceController.listarParaRegulacaoMedica`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/controller/OccurrenceController.java#L67-L70) | — |
| **MR** | `PUT /occurrence/{id}/regulacao` | [RegularEmergenciaMrService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteWebService/plataforma_inteligente_webservice/lib/Features/MedicoReguladorEmergencias/RegularEmergenciaMr/RegularEmergenciaMrService.dart#L17-L47) | [`OccurrenceController.atualizarRegulacao`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/controller/OccurrenceController.java#L84-L92) | Envia `ATUALIZAR_PAINEL_RO` (RO) e `ATUALIZAR_EMERGENCIAS_TARM` (TARM) |
| **MR** | `PUT /occurrence/{id}/cancelamento-mr` | [RegularEmergenciaMrService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteWebService/plataforma_inteligente_webservice/lib/Features/MedicoReguladorEmergencias/RegularEmergenciaMr/RegularEmergenciaMrService.dart#L49-L81) / [DefinirCondutaMrService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteWebService/plataforma_inteligente_webservice/lib/Features/MedicoReguladorEmergencias/DefinirCondutaMr/DefinirCondutaMrService.dart#L56-L88) | [`OccurrenceController.cancelarPeloMr`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/controller/OccurrenceController.java#L264-L281) | Envia `ATUALIZAR_EMERGENCIAS_TARM` (TARM) |
| **MR** | `GET /hospitais` | [DefinirCondutaMrService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteWebService/plataforma_inteligente_webservice/lib/Features/MedicoReguladorEmergencias/DefinirCondutaMr/DefinirCondutaMrService.dart#L90-L115) | [`HospitalController.listar`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/controller/HospitalController.java#L22-L25) | — |
| **MR** | `PUT /occurrence/conduta/{id}` | [DefinirCondutaMrService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteWebService/plataforma_inteligente_webservice/lib/Features/MedicoReguladorEmergencias/DefinirCondutaMr/DefinirCondutaMrService.dart#L18-L54) | [`OccurrenceController.atualizarConduta`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/controller/OccurrenceController.java#L94-L99) | Envia `Occurrence` JSON via `/ws/ambulance/{placa}` para a ambulância |
| **MR** | `PATCH /occurrence/{id}/risco-relatado/finalizar` | [MedicoReguladorEmergencieService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteWebService/plataforma_inteligente_webservice/lib/Features/MedicoReguladorEmergencias/MedicoReguladorEmergencieService.dart#L181-L210) | [`OccurrenceController.finalizarRiscoRelatado`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/controller/OccurrenceController.java#L207-L222) | — |
| **MR** | `PATCH /occurrence/{id}/finalizar-atendimento` | [MedicoReguladorEmergencieService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteWebService/plataforma_inteligente_webservice/lib/Features/MedicoReguladorEmergencias/MedicoReguladorEmergencieService.dart#L213-L234) | [`OccurrenceController.finalizarAtendimentoPeloMr`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/controller/OccurrenceController.java#L314-L324) | Envia `EMERGENCIA_FINALIZADA` (TARM e RO) |
| **RO** | `GET /occurrence?status=AGUARDANDO_DESPACHO` | [PainelPrincipalService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteWebService/plataforma_inteligente_webservice/lib/Features/RadioOperador/PainelPrincipal/PainelPrincipalService.dart#L15-L40) | [`OccurrenceController.listar`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/controller/OccurrenceController.java#L52-L55) | — |
| **RO** | `GET /ambulance` | [AmbulanciaService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteWebService/plataforma_inteligente_webservice/lib/Features/RadioOperador/AmbulanciaService.dart#L10-L35) | [`AmbulanceController.getAllAmbulances`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/controller/AmbulanceController.java#L46-L49) | — |
| **RO** | `PUT /occurrence/{id}/despacho` | [PainelPrincipalService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteWebService/plataforma_inteligente_webservice/lib/Features/RadioOperador/PainelPrincipal/PainelPrincipalService.dart#L118-L152) | [`OccurrenceController.despachar`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/controller/OccurrenceController.java#L101-L106) | Envia `Occurrence` JSON via `/ws/ambulance/{placa}`, `ATUALIZAR_EMERGENCIAS_TARM` e `ATUALIZAR_EMERGENCIAS_MR` |
| **RO** | `PATCH /occurrence/{id}/liberar-ambulancia` | [PainelPrincipalService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteWebService/plataforma_inteligente_webservice/lib/Features/RadioOperador/PainelPrincipal/PainelPrincipalService.dart#L95-L116) | [`OccurrenceController.liberarAmbulanciaPeloRo`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/controller/OccurrenceController.java#L298-L308) | Envia `AMBULANCIA_LIBERADA_RO` via `/ws/ambulance/{placa}`, `AGUARDANDO_FINALIZACAO_MR` (MR) e `ATUALIZAR_EMERGENCIAS_TARM` (TARM) |

---

### 4.2. Chamadas realizadas pelo `PlataformaInteligenteMobileApp` (Ambulância)

| Método e Rota HTTP | Serviço no MobileApp | Controller no BackEnd | Efeito Colateral no WebSocket |
| :--- | :--- | :--- | :--- |
| `POST /auth/login` | [LoginService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteMobileApp/ambulance_monitor_app/lib/service/LoginService.dart#L8-L36) | [`AuthController.login`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/controller/AuthController.java#L54-L104) | — |
| `GET /ambulance/byPlaca/{placa}` | [AmbulanceService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteMobileApp/ambulance_monitor_app/lib/service/AmbulanceService.dart#L19-L55) | [`AmbulanceController.getAmbulaceByPlaca`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/controller/AmbulanceController.java#L36-L39) | — |
| `PATCH /ambulance/patch` | [AmbulanceService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteMobileApp/ambulance_monitor_app/lib/service/AmbulanceService.dart#L57-L88) | [`AmbulanceController.patch`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/controller/AmbulanceController.java#L82-L95) | Sincroniza o status da `Occurrence` vinculada; envia `ATUALIZAR_PAINEL_RO` (sempre que o status da ambulância muda) e `AGUARDANDO_LIBERACAO_RO` (quando `status == awaitingRadioOperator`) |
| `GET /occurrence/byPlaca/{placa}` | [CRUService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteMobileApp/ambulance_monitor_app/lib/service/CRUService.dart#L57-L88) | [`OccurrenceController.getByPlaca`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/controller/OccurrenceController.java#L110-L113) | — |
| `PATCH /occurrence/patch` | [CRUService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteMobileApp/ambulance_monitor_app/lib/service/CRUService.dart#L98-L214) (`reportInability`, `updatePatients`, `cancelarOcorrencia`, `completeTriage`) | [`OccurrenceController.patch`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/controller/OccurrenceController.java#L140-L152) | Envia `RISCO_RELATADO` (MR e RO, se `inability` enviado) ou `TRIAGEM_CONCLUIDA` (MR, se `triageCompleted == true`) |
| `PATCH /occurrence/passagem-caso` | [AmbulanceService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteMobileApp/ambulance_monitor_app/lib/service/AmbulanceService.dart#L90-L107) | [`OccurrenceController.finalizarPassagemCaso`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/controller/OccurrenceController.java#L160-L196) | — |
| `PATCH /occurrence/{id}/abandonar-cena` | [CRUService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteMobileApp/ambulance_monitor_app/lib/service/CRUService.dart#L220-L257) | [`OccurrenceController.abandonarCena`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/controller/OccurrenceController.java#L336-L349) | Envia `ABANDONO_CENA` (TARM, MR e RO) e `ATUALIZAR_PAINEL_RO` (RO) |
| `POST /ambulanceTracking` | [ColetaEenviaDadosService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteMobileApp/ambulance_monitor_app/lib/service/ColetaEenviaDadosService.dart#L12-L85) | [`AmbulanceTrackingController.addAmbulanceTracking`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/controller/AmbulanceTrackingController.java#L23-L26) | — (Atualiza telemetria OBD-II e coordenadas GPS da ambulância no banco) |
| `POST /victim` | [VitimaService.dart](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteMobileApp/ambulance_monitor_app/lib/service/VitimaService.dart#L8-L86) | [`VictimController.addVictim`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/controller/VictimController.java#L42-L45) | — (Fluxo legado de cadastro de vítima) |

---

## 5. Catálogo de Eventos WebSocket

### 5.1. Canal `/ws/cru` (`BackEnd` $\rightarrow$ `WebService`)
Gerenciado por [`CruWebSocketHandler`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/websocket/CruWebSocketHandler.java#L14-L317) no BackEnd e consumido por [`CruWebSocketService`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteWebService/plataforma_inteligente_webservice/lib/DesingSystem/Core/CruWebSocketService.dart#L9-L119) no WebService:

| `tipo` do Evento JSON | Destinatários (`tipo` no JWT) | Quando é disparado | Callback no `CruWebSocketService` |
| :--- | :--- | :--- | :--- |
| `ATUALIZAR_EMERGENCIAS_MR` | `medicalRegulator` | Nova emergência criada pelo TARM (`EM_REGULACAO`), cobrança registrada ou ambulância despachada pelo RO | `onAtualizarEmergenciasMr` |
| `ATUALIZAR_EMERGENCIAS_TARM` | `assistantTechnician` | Regulação concluída pelo MR, cancelamento pelo MR, despacho pelo RO ou liberação de ambulância pelo RO | `onAtualizarEmergenciasTarm` |
| `ATUALIZAR_PAINEL_RO` | `radioOperator` | MR solicita ambulância, cobrança registrada, mudança de status da ambulância (`PATCH /ambulance/patch`) ou abandono de cena | `onAtualizarPainelRo` |
| `DESISTENCIA` | `medicalRegulator`, `radioOperator` | TARM registra ligação de desistência vinculada a uma ocorrência ativa | `onDesistencia` |
| `TRIAGEM_CONCLUIDA` | `medicalRegulator` | Ambulância conclui a triagem dos pacientes (`triageCompleted: true`) | `onTriagemConcluida` |
| `RISCO_RELATADO` | `medicalRegulator`, `radioOperator` | Ambulância envia relato de risco/inabilidade no local (`inability`) | `onRiscoRelatado` |
| `AGUARDANDO_LIBERACAO_RO` | `radioOperator` | Ambulância conclui atendimento/passagem de caso e muda status para `awaitingRadioOperator` | `onAguardandoLiberacaoRo` |
| `AGUARDANDO_FINALIZACAO_MR` | `medicalRegulator` | RO libera a ambulância (`PATCH /occurrence/{id}/liberar-ambulancia`) | `onAguardandoFinalizacaoMr` |
| `EMERGENCIA_FINALIZADA` | `assistantTechnician`, `radioOperator` | MR finaliza o atendimento (`PATCH /occurrence/{id}/finalizar-atendimento`) | `onEmergenciaFinalizada` |
| `ABANDONO_CENA` | `assistantTechnician`, `medicalRegulator`, `radioOperator` | Ambulância registra abandono de cena pela vítima (`PATCH /occurrence/{id}/abandonar-cena`) | `onAbandonoCena` |

### 5.2. Canal `/ws/ambulance/{placa}` (`BackEnd` $\rightarrow$ `MobileApp`)
Gerenciado por [`AmbulanceWebSocketHandler`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/websocket/AmbulanceWebSocketHandler.java#L13-L132) no BackEnd e consumido por [`CRUService.connect`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteMobileApp/ambulance_monitor_app/lib/service/CRUService.dart#L18-L55) no MobileApp:

| Payload Enviado | Quando é disparado | Como o MobileApp trata |
| :--- | :--- | :--- |
| **Objeto `Occurrence` completo (JSON)** | 1. RO despacha a ambulância (`PUT /occurrence/{id}/despacho`)<br/>2. MR define a conduta e o hospital (`PUT /occurrence/conduta/{id}`)<br/>3. Endpoint de teste (`GET /ambulance/teste/{ambulancePlate}`) | Converte em [`OccurrenceModel.fromJson`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteMobileApp/ambulance_monitor_app/lib/service/CRUService.dart#L51) e emite no `Stream<OccurrenceModel>` para atualizar a tela da ambulância |
| `{"tipo": "AMBULANCIA_LIBERADA_RO", "ocorrenciaId": "...", "statusAmbulancia": "replenishingMaterials"}` | RO confirma a liberação da ambulância (`PATCH /occurrence/{id}/liberar-ambulancia`) | Intercepta `json['tipo'] == 'AMBULANCIA_LIBERADA_RO'` e aciona o callback [`onAmbulanceReleased`](file:///C:/Users/vinia/DocumentosForaDaNuvem/PlataformaInteligenteMobileApp/ambulance_monitor_app/lib/service/CRUService.dart#L46-L49), levando o app para a tela de reabastecimento de materiais |
