<div align="center">

# Plataforma Inteligente BackEnd

[![Java](https://img.shields.io/badge/Java-17%2B-ED8B00?logo=openjdk&logoColor=white)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.3-6DB33F?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-15%2B-4169E1?logo=postgresql&logoColor=white)](https://www.postgresql.org/)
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

**Plataforma Inteligente BackEnd** is the centralized server engine of the Smart Urban Emergency Management Platform (SAMU / Emergency Fleet), created as part of the Mackenzie Smart Cities initiative.

The backend manages the entire life cycle of urban medical emergencies:
1. **Intake & Triage (TARM):** Reception of emergency 192 calls and preliminary severity categorization.
2. **Medical Regulation (Regulação Médica):** Clinical decision-making and authorization of mobile emergency response.
3. **Dispatch & Tracking:** Unit allocation and real-time bidirectional WebSocket geolocation streaming.
4. **Hospital Handoff:** Electronic notification to receiving hospitals with patient vital signs and ETA.

## Features

- **Bidirectional WebSocket Communication:** Dedicated endpoints for live ambulance GPS coordinates, telemetry streaming, and instant dispatcher broadcasts.
- **End-to-End Emergency Lifecycle:** Structured state machine handling occurrences across creation, regulation, dispatch, on-scene care, and completion.
- **Robust Security & RBAC:** Spring Security implementation with stateless JWT authentication, password hashing, and role separation (TARM, Médico Regulador, Socorrista, Hospital).
- **Anti-Brute Force & Rate Limiting:** Built-in login delay service and request rate limiting to protect critical infrastructure endpoints.
- **Comprehensive Domain Model:** Manages Ambulances, Occurrences, Hospitals, Victims, and Paramedics with Spring Data JPA.

## Architecture & UML

The repository includes extensive software engineering architectural artifacts under the `UML/` directory:
- [HTTP and WebSocket Interaction Specs](UML/interacoes_http_websocket.md)
- [Public High-Level Architectural Diagrams](UML/diagrama_didatico_publico_geral.md)
- [PlantUML Use Case and Class Diagrams](UML/useCase/useCase.plantuml)
- [Astha UML Models](UML/astha/)

## Built With

- **Java 17**
- **Spring Boot 3.3.3**
- **Spring Security** with JJWT (JSON Web Token)
- **Spring Data JPA** with Hibernate ORM
- **Spring WebSocket** with custom Handshake Interceptors
- **PostgreSQL** (Production) / H2 (In-memory testing)
- **Maven** build automation

## Getting Started

### Requirements

- Java Development Kit (JDK) 17 or later
- Maven 3.8+ (or use the included `./mvnw` wrapper)
- PostgreSQL 15+ database instance

### Database Setup

Ensure a PostgreSQL database is accessible and matches the configuration in `application.properties`:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/ambulancemonitor
spring.datasource.username=postgres
spring.datasource.password=your_password
```

### Installation & Run

```bash
git clone https://github.com/hyauss/PlataformaInteligenteBackEnd.git
cd PlataformaInteligenteBackEnd/ambulancemonitor/ambulancemonitor
./mvnw clean spring-boot:run
```

By default, the REST and WebSocket services start at `http://localhost:8080`.

## Project Structure

```
ambulancemonitor/ambulancemonitor/src/main/java/br/mackenzie/it/smarcities/ambulancemonitor/
├── controller/         REST endpoints (Ambulance, Occurrence, Hospital, Auth, Victim)
├── websocket/          Ambulance and CRU WebSocket handlers and interceptors
├── service/            Business rules, occurrence workflow, token generation, rate limiting
├── repository/         Spring Data JPA entity persistence
├── model/              Domain models (Occurrence, Ambulance, Victim, Hospital, Despacho)
├── dto/                Request and response Data Transfer Objects
├── security/           JWT authentication filter and SecurityFilterChain configuration
└── config/             WebSocket and CORS configurations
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
