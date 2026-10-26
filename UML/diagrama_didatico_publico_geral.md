# Comunicação entre WebService, Servidor e Ambulância

* **HTTP (`───►`)**: Envio de dados e ações (quando alguém preenche ou clica em algo).
* **WebSocket (`- - ►`)**: Avisos em tempo real (atualiza a tela na hora, sem recarregar).

---

## 1. Visão Geral

```mermaid
flowchart LR
    WEB["🖥️ WebService<br/>(Central)"]
    SRV["☁️ Servidor<br/>(BackEnd)"]
    AMB["🚑 Ambulância<br/>(App Mobile)"]

    WEB -->|"HTTP: Cria emergência, regula<br/>e despacha ambulância"| SRV
    SRV -.->|"WebSocket: Atualiza o painel<br/>e exibe alertas ao vivo"| WEB

    SRV -.->|"WebSocket: Envia novo chamado<br/>e destino do hospital"| AMB
    AMB -->|"HTTP: Envia dados do paciente,<br/>status e localização"| SRV
```

---

## 2. Passo a Passo Resumido

```mermaid
sequenceDiagram
    autonumber
    actor Web as 🖥️ WebService
    participant Srv as ☁️ Servidor
    actor Amb as 🚑 Ambulância

    Web->>Srv: HTTP: Cadastra emergência e solicita ambulância
    Srv--)Web: WebSocket: Atualiza painel da Central

    Web->>Srv: HTTP: Despacha uma ambulância disponível
    Srv--)Amb: WebSocket: Envia o chamado para a Ambulância

    Amb->>Srv: HTTP: Envia triagem do paciente e localização
    Srv--)Web: WebSocket: Avisa a Central que a triagem terminou

    Web->>Srv: HTTP: Médico define a conduta e o Hospital
    Srv--)Amb: WebSocket: Envia o Hospital escolhido para a Ambulância

    Amb->>Srv: HTTP: Conclui entrega no hospital e pede liberação
    Srv--)Web: WebSocket: Avisa a Central sobre o fim do atendimento

    Web->>Srv: HTTP: Libera a ambulância e encerra a ocorrência
    Srv--)Amb: WebSocket: Libera a Ambulância para novo chamado
```
