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

The intended application is a REST API for operating a configurable fruit machine. The current implementation provides the domain foundation: machine configuration validation, random spin generation, single-pass spin analysis, prize-strategy evaluation, and monetary entitlement calculations. REST endpoints, game orchestration, payout processing, persistence, and deployment support remain planned.

## Game Rules

The domain currently supports random slot generation and configurable eligibility rules for the following outcomes:

- Jackpot
- Full house
- Small prizes
- Free play credits
- Float management

Prize entitlement is currently calculated independently of available-funds processing. Float updates, cash payouts, free-play compensation, and end-to-end game execution remain planned.

## Technologies Used

### Currently implemented

- Java 21
- Spring Boot 4.2.0
- Maven Wrapper
- Spring Web
- Jakarta Validation
- JUnit 5 and Mockito, supplied through Spring Boot's test support
- Domain unit tests for configuration, spin generation, spin analysis, prize rules, and prize evaluation

### Planned

- PostgreSQL
- Spring Data JPA
- Flyway
- Testcontainers
- Docker and Docker Compose
- Springdoc OpenAPI
- GitHub Actions

## Architecture

The current domain layer is independent of Spring and contains configuration, spin generation, spin analysis, and prize-rule components. The intended wider design is a conventional layered architecture:

- Independent domain logic for game rules and outcomes
- REST controllers for HTTP concerns
- Application services for use-case orchestration
- A persistence layer for configuration and game state

Controllers, application services, persistence, and API DTOs remain planned.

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

The application currently exposes no fruit-machine API operations or game-engine workflow.

## API Documentation

API documentation is planned through Springdoc OpenAPI once REST endpoints are implemented. There are currently no API endpoints or generated OpenAPI documentation.

## Testing

The current suite contains 113 passing tests: configuration validation, spin generation, spin analysis, prize rules, prize evaluation, and the Spring Boot context-load test. Run all tests with `clean verify` using the platform-specific Maven Wrapper command in [Setup](#setup).

Future coverage is expected to include domain and application tests, integration tests with Testcontainers, and API-level tests.

## Engineering Decisions

See the [Engineering Decision Log](docs/DECISIONS.md).

## AI Usage

See the [AI Usage Log](docs/AI_USAGE.md).

## Limitations and Future Improvements

Planned work includes the game engine, float updates, payout and free-play processing, REST API, persistence, API documentation, containerised local development, CI, and integration testing. Configuration resource safeguards, `SpinResult` financial-invariant validation and tests, `MachineState` tests, and composed domain-flow tests are deliberately deferred to later milestones.

## Author

Tony Broadbent
