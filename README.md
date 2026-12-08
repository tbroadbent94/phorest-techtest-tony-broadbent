# Phorest Fruit Machine

A Java 21 Spring Boot REST API for a configurable fruit machine. It generates spins, evaluates prize rules, manages float and free-play balances, and exposes the current machine state. The submission uses one in-memory machine instance.

## Prerequisites

- Java 21
- Docker (only to build and run the container)

Maven is provided through the Maven Wrapper; a separate Maven installation is not required.

## Build, run and test

Build and run the full automated test suite:

```powershell
# Windows (PowerShell or Command Prompt)
.\mvnw.cmd verify
```

```bash
# Linux/macOS
./mvnw verify
```

The latest local verification completed with 209 passing tests, with no failures, errors, or skipped tests.

Start the application (it listens on `http://localhost:8080`):

```powershell
# Windows
.\mvnw.cmd spring-boot:run
```

```bash
# Linux/macOS
./mvnw spring-boot:run
```

## Docker

The Docker image builds the application and runs `./mvnw verify` during its build stage.

```bash
docker build -t phorest-fruit-machine .
docker run --rm -p 8080:8080 phorest-fruit-machine
```

The container runs as a non-root user and exposes port 8080. The image build, container startup, and `GET` and `POST` API calls have been manually verified.

## REST API

All endpoints use JSON. Responses use HTTP 200 on success. Validation, malformed JSON, and invalid domain configuration return RFC 9457 `ProblemDetail` responses with HTTP 400. A configuration update while free plays remain returns HTTP 409. Unknown paths and unsupported methods return 404 and 405 respectively.

### Get machine state

`GET /api/machine`

The initial machine has four slots, four colours, a minimum adjacent-match threshold of two, a play cost of `1.00`, and a starting/current float of `100.00`.

```bash
curl http://localhost:8080/api/machine
```

```json
{
  "configuration": {
    "slotCount": 4,
    "colours": ["Black", "White", "Green", "Yellow"],
    "minAdjacentMatches": 2,
    "playCost": 1.00,
    "startFloat": 100.00
  },
  "currentFloat": 100.00,
  "remainingFreePlays": 0
}
```

Status: `200 OK`.

### Play

`POST /api/machine/play`

No request body is required. Slot values and prize outcome are random, so the following is representative. A paid play charges the configured play cost; a free play is used automatically when available.

```bash
curl -X POST http://localhost:8080/api/machine/play
```

```json
{
  "slots": ["Black", "White", "Green", "Black"],
  "outcome": "NO_PRIZE",
  "freePlayUsed": false,
  "amountCharged": 1.00,
  "prizeAmount": 0.00,
  "cashPayout": 0.00,
  "freePlaysCredited": 0,
  "remainingFreePlays": 0,
  "remainingFloat": 101.00
}
```

Status: `200 OK`.

### Replace machine configuration

`PUT /api/machine/configuration`

A successful update replaces the configuration and resets the current float to `startFloat`. It is rejected if free-play credits remain.

```bash
curl -X PUT http://localhost:8080/api/machine/configuration \
  -H "Content-Type: application/json" \
  -d '{
    "slotCount": 3,
    "colours": ["Red", "Blue", "Green"],
    "minAdjacentMatches": 2,
    "playCost": 0.50,
    "startFloat": 25.00
  }'
```

```json
{
  "configuration": {
    "slotCount": 3,
    "colours": ["Red", "Blue", "Green"],
    "minAdjacentMatches": 2,
    "playCost": 0.50,
    "startFloat": 25.00
  },
  "currentFloat": 25.00,
  "remainingFreePlays": 0
}
```

Status: `200 OK`; `400 Bad Request` for invalid configuration; `409 Conflict` if free plays remain.

Configuration requires at least three slots and enough unique, non-blank colours for those slots. `minAdjacentMatches` must be from two to one fewer than the slot count; `playCost` must be positive; `startFloat` must be non-negative; and monetary values allow at most two decimal places.

## Architecture

The application uses a small layered design:

- The domain layer contains immutable configuration/state models, spin generation and analysis, ordered prize strategies, payout calculation, and the game engine.
- `MachineService` owns the single in-memory machine and synchronises play, state reads, and reconfiguration within one application instance.
- The REST layer maps DTOs to the service and provides centralised `ProblemDetail` error handling.

The [Engineering Decision Log](docs/DECISIONS.md) records the relevant rules and trade-offs. AI assistance is disclosed in the [AI Usage Log](docs/AI_USAGE.md).

## Deliberate omissions and future improvements

This exercise intentionally keeps machine state in memory and supports one machine instance.

Technical improvements could add:

- persistent machine state and transactional concurrency control across multiple application instances;
- idempotency protection for retried play requests;
- spin transaction history for financial reconciliation;
- automated CI verification; and
- statistical analysis of prize probabilities and free-play accumulation.

Optional gameplay enhancements could add configurable prize rules and payout multipliers, weighted colour probabilities for greater control of game economics, hold and nudge mechanics, progressive jackpots and further prize combinations, and multiple independently configured machines. The existing strategy-based prize rules provide a foundation for extending prize behaviour.
