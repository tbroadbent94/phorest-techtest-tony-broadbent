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

The application is a REST API for operating a configurable fruit machine. It implements configuration validation, random spin generation, single-pass spin analysis, prize-strategy evaluation, payout processing, float and free-play state management, and REST endpoints for playing, inspecting, and reconfiguring the machine. Machine state is held in memory for this submission.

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
- SLF4J application logging
- Domain, service, concurrency, and MockMvc API tests

### Remaining work

- PostgreSQL
- Spring Data JPA
- Flyway
- Testcontainers
- Docker and Docker Compose
- Generated OpenAPI documentation
- GitHub Actions

## Architecture

The domain layer remains independent of Spring and contains configuration and state models, spin generation and analysis, prize-rule evaluation, `PayoutCalculator`, and `GameEngine`. The application layer contains `MachineService`, which manages one in-memory machine with synchronised operations. The REST layer contains request and response DTOs, `MachineController`, and centralised `ProblemDetail` exception handling.

- Independent domain logic for game rules and outcomes.
- A synchronised application service for stateful use cases.
- REST controllers and DTOs for HTTP concerns.
- Explicit Spring configuration for domain-component wiring.

Persistence remains future work; a production design would replace in-memory state with transactional storage and database-level concurrency control.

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

The API exposes:

- `POST /api/machine/play`
- `GET /api/machine`
- `PUT /api/machine/configuration`

Successful operations return HTTP 200. Request fields are validated at the HTTP boundary, while domain validation remains authoritative for configuration rules such as colour uniqueness and monetary precision.

## API Documentation

The API uses JSON request and response bodies with RFC 9457 `ProblemDetail` errors. Generated OpenAPI documentation remains future work.

## Testing

The current suite contains 209 passing tests: domain validation and game rules, payout processing, `GameEngine`, `MachineService` state transitions and concurrency, REST request validation and exception handling, MockMvc endpoints, and Spring context startup. Run all tests with `clean verify` using the platform-specific Maven Wrapper command in [Setup](#setup).

Container-backed persistence and end-to-end deployment tests remain future work.

## Engineering Decisions

See the [Engineering Decision Log](docs/DECISIONS.md).

## AI Usage

See the [AI Usage Log](docs/AI_USAGE.md).

## Limitations and Future Improvements

In-memory state resets on restart and is suitable only for a single application instance. Remaining work includes persistence, schema migrations, containerisation, CI, generated OpenAPI documentation, and external monitoring. Configuration resource safeguards, persistent audit history, idempotency, and database-backed concurrency control are also out of scope.

## Author

Tony Broadbent
