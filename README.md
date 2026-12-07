# Phorest Fruit Machine

Technical assessment project for a configurable fruit machine REST API.

## Table of Contents

- [General Information](#general-information)
- [Game Rules](#game-rules)
- [Technologies Used](#technologies-used)
- [Architecture](#architecture)
- [Setup](#setup)
- [Usage](#usage)
- [API Documentation](#api-documentation)
- [Testing](#testing)
- [Engineering Decisions](#engineering-decisions)
- [AI Usage](#ai-usage)
- [Limitations and Future Improvements](#limitations-and-future-improvements)
- [Author](#author)

## General Information

The intended application is a REST API for operating a configurable fruit machine. The repository currently contains the initial Spring Boot application scaffold only; game behaviour, API endpoints, persistence, and deployment support have not yet been implemented.

## Game Rules

The planned game supports random slot generation and configurable rules for the following outcomes:

- Jackpot
- Full house
- Small prizes
- Free play credits
- Float management

The exact symbol combinations, prize values, float limits, and free-play behaviour will be defined as part of the game-rule configuration. No game rules are operational yet.

## Technologies Used

### Currently implemented

- Java 21
- Spring Boot 4.2.0
- Maven Wrapper
- Spring Web
- Jakarta Validation
- Generated Spring Boot context test

### Planned

- PostgreSQL
- Spring Data JPA
- Flyway
- Testcontainers
- Docker and Docker Compose
- Springdoc OpenAPI
- GitHub Actions

## Architecture

The intended design is a conventional layered architecture:

- Independent domain logic for game rules and outcomes
- REST controllers for HTTP concerns
- Application services for use-case orchestration
- A persistence layer for configuration and game state

Only the Spring Boot application entry point and context test currently exist; the planned layers are not yet implemented.

## Setup

Java 21 is required. The included Maven Wrapper downloads the configured Maven version automatically, so Maven does not need to be installed separately.

Build and test on Windows (PowerShell or Command Prompt):

```powershell
.\mvnw.cmd clean verify
```

Build and test on Linux/macOS:

```bash
./mvnw clean verify
```

## Usage

Start the current Spring Boot application on Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Start it on Linux/macOS:

```bash
./mvnw spring-boot:run
```

The application currently exposes no fruit-machine API operations.

## API Documentation

API documentation is planned through Springdoc OpenAPI once REST endpoints are implemented. There are currently no API endpoints or generated OpenAPI documentation.

## Testing

The current test suite contains the generated Spring Boot context-load test. Run all tests with `clean verify` using the platform-specific Maven Wrapper command in [Setup](#setup).

Future coverage is expected to include domain and application tests, integration tests with Testcontainers, and API-level tests.

## Engineering Decisions

See the [Engineering Decision Log](docs/DECISIONS.md).

## AI Usage

See the [AI Usage Log](docs/AI_USAGE.md).

## Limitations and Future Improvements

The project is currently limited to its application scaffold. Planned work includes the game domain and configurable rules, REST API, persistence, validation, API documentation, containerised local development, CI, and broader automated test coverage.

## Author

Tony Broadbent
