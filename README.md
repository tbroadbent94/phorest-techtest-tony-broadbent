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

The intended application is a REST API for operating a configurable fruit machine. The current implementation provides the domain foundation: machine configuration validation, random spin generation, single-pass spin analysis, prize-strategy evaluation, monetary entitlement and payout calculations, and `GameEngine` orchestration of float and free-play state. REST endpoints, persistence, and deployment support remain planned.

## Game Rules

The domain currently supports random slot generation and configurable eligibility rules for these prize outcomes:

- Jackpot
- Full house
- Small prizes

Supporting mechanics manage paid-play float contributions, cash payouts, free-play redemption, and compensation where the available float cannot cover a non-jackpot entitlement. `GameEngine` returns the resulting balances without mutating the supplied machine state.

## Technologies Used

### Currently implemented

- Java 21
- Spring Boot 4.2.0
- Maven Wrapper
- Spring Web
- Jakarta Validation
- JUnit 5 and Mockito, supplied through Spring Boot's test support
- Domain unit tests for configuration and state validation, spin generation and analysis, prize rules and evaluation, payout processing, result consistency, and game-engine orchestration

### Planned

- PostgreSQL
- Spring Data JPA
- Flyway
- Testcontainers
- Docker and Docker Compose
- Springdoc OpenAPI
- GitHub Actions

## Architecture

The current domain layer is independent of Spring and contains configuration and state models, spin generation and analysis, prize-rule evaluation, `PayoutCalculator`, and `GameEngine`. The intended wider design is a conventional layered architecture:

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

The game engine is implemented as a domain component, but the application currently exposes no fruit-machine REST operations or HTTP workflow.

## API Documentation

API documentation is planned through Springdoc OpenAPI once REST endpoints are implemented. There are currently no API endpoints or generated OpenAPI documentation.

## Testing

The current suite contains 193 passing tests: configuration and state validation, spin generation and analysis, prize rules and evaluation, payout calculations, result consistency, game-engine orchestration, and the Spring Boot context-load test. Run all tests with `clean verify` using the platform-specific Maven Wrapper command in [Setup](#setup).

Future coverage is expected to include domain and application tests, integration tests with Testcontainers, and API-level tests.

## Engineering Decisions

See the [Engineering Decision Log](docs/DECISIONS.md).

## AI Usage

See the [AI Usage Log](docs/AI_USAGE.md).

## Limitations and Future Improvements

Planned work includes REST API integration, persistence, API documentation, containerised local development, CI, and integration testing. Configuration resource safeguards, concurrency control, persistent audit history, and broader application-level flow tests remain deferred to later milestones.

## Author

Tony Broadbent
