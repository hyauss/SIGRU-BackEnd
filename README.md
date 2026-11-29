<div align="center">

# Plataforma Inteligente BackEnd

[![Java](https://img.shields.io/badge/Java-17%2B-ED8B00?logo=openjdk&logoColor=white)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.3-6DB33F?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![MongoDB](https://img.shields.io/badge/MongoDB-Atlas%20%2F%20NoSQL-47A248?logo=mongodb&logoColor=white)](https://www.mongodb.com/)
[![WebSocket](https://img.shields.io/badge/WebSocket-Real--Time-010101)](https://spring.io)
[![Spring Security](https://img.shields.io/badge/Security-JWT%20RBAC-6DB33F?logo=springsecurity&logoColor=white)](https://spring.io/projects/spring-security)
[![License](https://img.shields.io/badge/License-MIT-green)](LICENSE)

Core Spring Boot backend service orchestrating real-time ambulance dispatching, emergency triage, vehicle telemetry tracking, and hospital patient handoff.

</div>

## Table of Contents

- [About](#about)
- [Features](#features)
- [Architecture & UML](#architecture--uml)
- [Built With](#built-with)
- [Getting Started](#getting-started)
- [Project Structure](#project-structure)
- [Team](#team)
- [License](#license)

## About

**Plataforma Inteligente BackEnd** is the centralized server engine of the Smart Urban Emergency Management Platform, created as an academic capstone project (TCC) under the Mackenzie Smart Cities initiative.

> **Academic Disclaimer:** This project is an academic prototype inspired by Brazilian public emergency regulation workflows (SAMU 192 / CRU) and has no official affiliation with SAMU or the Brazilian Ministry of Health.

The backend manages the entire life cycle of urban medical emergencies:
1. **Intake & Triage (TARM):** Reception of emergency 192 calls and preliminary severity categorization.
2. **Medical Regulation (Regulação Médica):** Clinical decision-making and authorization of mobile emergency response.
3. **Dispatch & Tracking:** Unit allocation and real-time bidirectional WebSocket geolocation streaming.
4. **Hospital Handoff:** Electronic notification to receiving hospitals with patient vital signs and ETA.

## Features

- **Bidirectional WebSocket Communication:** Dedicated endpoints for live ambulance GPS coordinates, telemetry streaming, and instant dispatcher broadcasts.
- **End-to-End Emergency Lifecycle:** Structured state machine handling occurrences across creation, regulation, dispatch, on-scene care, and completion.
- **Robust Security & RBAC:** Spring Security implementation with stateless JWT authentication, BCrypt password hashing, and role separation (TARM, Médico Regulador, Rádio Operador, Socorrista).
- **Anti-Brute Force & Rate Limiting:** Built-in login delay service and Bucket4j/Caffeine request rate limiting to protect authentication endpoints.
- **Comprehensive Domain Model:** Manages Ambulances, Occurrences, Hospitals, Victims, and Paramedics with Spring Data MongoDB.

## Architecture & UML

The repository includes extensive software engineering architectural artifacts under the `UML/` directory:
- [HTTP and WebSocket Interaction Specs (PT)](UML/interacoes_http_websocket.md) / [(EN)](UML/interacoes_http_websocket_en.md)
- [Public High-Level Architectural Diagrams (PT)](UML/diagrama_didatico_publico_geral.md) / [(EN)](UML/diagrama_didatico_publico_geral_en.md)
- [PlantUML Use Case Diagram](UML/useCase/useCase.plantuml) and [Class Diagram](UML/diagramaDeClasses/diagramaClasse.plantuml)
- [Astah UML Models](UML/astha/)

## Built With

- **Java 17**
- **Spring Boot 3.3.3**
- **Spring Security** with JWT (`com.auth0:java-jwt` & `jjwt`)
- **Spring Data MongoDB**
- **Spring WebSocket** with custom JWT Handshake Interceptors
- **Bucket4j & Caffeine** for rate limiting and caching
- **Maven** build automation

## Getting Started

### Requirements

- Java Development Kit (JDK) 17 or later
- Maven 3.8+ (or use the included `./mvnw` wrapper)
- MongoDB instance (local MongoDB or MongoDB Atlas)

### Environment Configuration

Copy the template file `.env.example` to `.env` inside `ambulancemonitor/ambulancemonitor/` and fill in your credentials (`.env` is gitignored and loaded automatically via `spring.config.import`):

```bash
cd ambulancemonitor/ambulancemonitor
cp .env.example .env
```

Required variables in `.env` (or exported as OS environment variables):
```dotenv
JWT_SECRET=replace-with-a-strong-random-secret-key
JWT_EXPIRATION_HOURS=2
MONGODB_URI=mongodb+srv://<username>:<password>@<cluster>.mongodb.net/?appName=EmergencyMonitor
MONGODB_DATABASE=EmergencyMonitor
CORS_ALLOWED_ORIGINS=http://localhost:*,http://127.0.0.1:*
PORT=8080
```

### Installation & Run

```bash
git clone https://github.com/hyauss/PlataformaInteligenteBackEnd.git
cd PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor
cp .env.example .env
# Edit .env with your MongoDB URI and JWT secret
./mvnw clean spring-boot:run
```

By default, the REST and WebSocket services start at `http://localhost:8080`.

## Project Structure

```
ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/
├── controller/         REST endpoints (Ambulance, Occurrence, Hospital, Auth, Victim, Socorrista)
├── websocket/          Ambulance and CRU WebSocket handlers and JWT handshake interceptors
├── service/            Business rules, occurrence workflow, token generation, rate limiting
├── repository/         Spring Data MongoDB repositories
├── model/              Domain documents and enums (Occurrence, Ambulance, Victim, Hospital, Despacho)
├── dto/                Request and response Data Transfer Objects
├── security/           JWT authentication filter
└── config/             Spring Security, WebSocket, and CORS configurations
```

## Team

<div align="center">
  <table>
    <tr>
      <td align="center" width="25%">
        <a href="https://github.com/hyauss"><img src="https://github.com/hyauss.png" width="90" alt="Vinicius Marques"/></a>
        <br/><sub><b>Vinicius Marques</b></sub><br/><br/>
        <a href="https://github.com/hyauss"><img src="https://skillicons.dev/icons?i=github" alt="GitHub"/></a>
        <a href="https://www.linkedin.com/in/vinicius-marques-966918274/"><img src="https://skillicons.dev/icons?i=linkedin" alt="LinkedIn"/></a>
      </td>
      <td align="center" width="25%">
        <a href="https://github.com/julia-petersen"><img src="https://github.com/julia-petersen.png" width="90" alt="Júlia Petersen"/></a>
        <br/><sub><b>Júlia Petersen</b></sub><br/><br/>
        <a href="https://github.com/julia-petersen"><img src="https://skillicons.dev/icons?i=github" alt="GitHub"/></a>
      </td>
      <td align="center" width="25%">
        <a href="https://github.com/RafaelMRos"><img src="https://github.com/RafaelMRos.png" width="90" alt="Rafael M. Ros"/></a>
        <br/><sub><b>Rafael M. Ros</b></sub><br/><br/>
        <a href="https://github.com/RafaelMRos"><img src="https://skillicons.dev/icons?i=github" alt="GitHub"/></a>
      </td>
      <td align="center" width="25%">
        <a href="https://github.com/gab080305"><img src="https://github.com/gab080305.png" width="90" alt="Gabriel Albertini"/></a>
        <br/><sub><b>Gabriel Albertini</b></sub><br/><br/>
        <a href="https://github.com/gab080305"><img src="https://skillicons.dev/icons?i=github" alt="GitHub"/></a>
      </td>
    </tr>
  </table>
</div>

## License

Released under the [MIT License](LICENSE). Copyright (c) 2026 Vinicius Marques, Júlia Petersen, Rafael M. Ros and Gabriel Albertini.
