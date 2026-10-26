# Communication Between WebService, Server, and Ambulance

* **HTTP (`───►`)**: Sending data and actions (when someone fills out a form or clicks something).
* **WebSocket (`- - ►`)**: Real-time notifications (updates the screen instantly without reloading).

---

## 1. Overview

```mermaid
flowchart LR
    WEB["🖥️ WebService<br/>(Dispatch Center)"]
    SRV["☁️ Server<br/>(BackEnd)"]
    AMB["🚑 Ambulance<br/>(Mobile App)"]

    WEB -->|"HTTP: Creates emergency, regulates,<br/>and dispatches ambulance"| SRV
    SRV -.->|"WebSocket: Updates dashboard<br/>and displays live alerts"| WEB

    SRV -.->|"WebSocket: Sends new emergency call<br/>and destination hospital"| AMB
    AMB -->|"HTTP: Sends patient data,<br/>status, and location"| SRV
```

---

## 2. Step-by-Step Summary

```mermaid
sequenceDiagram
    autonumber
    actor Web as 🖥️ WebService
    participant Srv as ☁️ Server
    actor Amb as 🚑 Ambulance

    Web->>Srv: HTTP: Registers emergency and requests ambulance
    Srv--)Web: WebSocket: Updates Dispatch Center dashboard

    Web->>Srv: HTTP: Dispatches an available ambulance
    Srv--)Amb: WebSocket: Sends the emergency call to the Ambulance

    Amb->>Srv: HTTP: Sends patient triage and location
    Srv--)Web: WebSocket: Notifies Dispatch Center that triage is complete

    Web->>Srv: HTTP: Medical Regulator defines care plan and Hospital
    Srv--)Amb: WebSocket: Sends the selected Hospital to the Ambulance

    Amb->>Srv: HTTP: Completes hospital handover and requests release
    Srv--)Web: WebSocket: Notifies Dispatch Center that service has ended

    Web->>Srv: HTTP: Releases the ambulance and closes the incident
    Srv--)Amb: WebSocket: Releases the Ambulance for a new call
```
