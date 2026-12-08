# Engineering Decision Log

This document records requirements interpretations, architectural decisions, alternatives considered, and engineering trade-offs. Initial decisions were established during requirements analysis and will be revisited where necessary during implementation.

The current implementation includes domain-level validation and game logic, in-memory machine state, REST endpoints, request and response DTOs, centralised error handling, application-level logging, automated service and API tests, and Docker containerisation. Persistence, generated API documentation, and CI remain future work.

## Architecture

Use a conventional layered architecture with independent domain logic.

- Controllers handle HTTP communication.
- Services orchestrate stateful operations.
- The domain layer contains game logic, prize evaluation, and financial calculations.
- A future persistence layer would manage database access.
- Domain models, persistence entities, and API DTOs remain separate.
- Use manual mapping between representations.

A full hexagonal architecture, multi-module Maven project, and automated mapping libraries were considered unnecessary for the application scope. Architectural packages will be introduced as functionality is implemented rather than created empty upfront.

## Float Contribution

The cost of a paid play is added to the float before prize calculation. Adding the contribution after payout was considered, but contributing before evaluation allows the current stake to fund the prize and ensures that a jackpot can exhaust the entire available float.

## Prize Precedence

Award a maximum of one prize per spin in this order:

1. Jackpot.
2. Full house.
3. Small prize.
4. No prize.

Multiple matching groups within one spin do not result in multiple small prizes.

## Adjacency

Slots are evaluated linearly: the first and last slots are not adjacent. The configured matching threshold is the minimum consecutive matching-slot count, rather than an exact count.

## Monetary Precision

Use `BigDecimal` for monetary values to avoid floating-point precision errors. Monetary configuration accepts at most two decimal places and rejects greater precision. Calculated monetary payouts are rounded down to two decimal places.

## Insufficient Float

When the float cannot cover a non-jackpot prize, pay the available cash and convert the remaining monetary shortfall into free plays. Calculate free plays by dividing the shortfall by the play cost and rounding down to a whole play.

Rounding up could award credits exceeding the original prize entitlement. Rounding down avoids overcompensation, although fractional remainders are not compensated or carried forward.

## Free Play Management

Outstanding free plays are retained in machine state and consumed automatically before charging for a paid play. Free plays do not add funds to the float, but otherwise follow the same prize rules as paid plays, including eligibility for further free-play compensation.

The scope assumes one machine and one active player; player accounts and transferable credits are excluded. A known commercial limitation is that repeated free plays against an insufficient float could produce further free-play credits and increase the outstanding balance. The selected requirements interpretation is preserved rather than restricted arbitrarily; production use would require product and commercial review.

## Configuration Validation

The implemented validation rules are:

- At least three slots.
- At least as many unique colours as slots.
- Non-null, non-blank, unique colour names.
- An adjacency threshold from two to one less than the slot count.
- Positive play cost.
- Non-negative starting float.
- At most two decimal places for monetary values.

A two-slot machine would always produce either a jackpot or full house. The minimum slot and colour requirements preserve distinct outcomes and the possibility of a losing spin.

Configured colour names are stripped of leading and trailing whitespace while retaining their supplied casing for display. Uniqueness is enforced case-insensitively using `Locale.ROOT`; duplicate colours are rejected rather than silently removed. The configured order is preserved.

Operational safeguards limiting slots to 10,000, colours to 10,000, and colour-name length to 50 characters are deliberately deferred. They are safeguards rather than explicit requirements and should be added before accepting untrusted configuration requests.

## Reconfiguration

Reconfiguration is treated as initialising a new game, not editing an active one. A successful reconfiguration replaces the existing configuration and resets the float to the supplied starting value.

Reconfiguration is rejected when free-play credits remain, preventing earned credits from being silently discarded. Invalid or rejected requests leave existing machine state unchanged. Reconciliation of the prior float is an operator responsibility outside application scope.

## Prize Evaluation

Use the Strategy pattern for jackpot, full-house, and small-prize evaluation. A shared single traversal of generated slots calculates:

- Unique colour count.
- Longest consecutive matching sequence.

A `HashSet` tracks unique colours alongside a consecutive-match counter. This has expected O(n) complexity and avoids repeated full traversal for each rule. Strategies are evaluated in explicit precedence order and the first matching rule is selected. Prize evaluation remains separate from payout calculation.

New prize rules needing other statistics may require the shared spin analysis to expand.

## Prize Strategy Registration and Precedence

Three approaches were considered for registering prize strategies:

- Direct instantiation within `PrizeEvaluator`.
- Constructor injection of an explicitly ordered list of `PrizeRule` implementations.
- Spring component discovery using ordering annotations.

Constructor injection was selected because it keeps the domain independent of Spring, reduces coupling to concrete implementations, makes prize precedence explicit, and allows additional rules without modifying the evaluator. The supplied strategy list is defensively copied to prevent subsequent modification. Empty strategy collections are rejected during construction because they represent invalid application configuration, not legitimate game behaviour.

Jackpot takes precedence over small prize because a jackpot also satisfies the adjacent matching condition. Full house is mutually exclusive with the other existing prize conditions, but an explicit hierarchy is retained for clarity and future extensibility. The trade-off is that application wiring is responsible for registering strategies in the correct order.

All strategies operate on precomputed spin statistics, avoiding repeated traversal of the slot collection. Each existing rule evaluates in constant time regardless of the number of slots.

## Prize Strategy Extensibility

Following a review of the initial strategy implementation, two extensibility limitations were identified:

- Future prize eligibility conditions could require statistics not currently provided by `SpinAnalyser`.
- Centralising prize-specific monetary calculations in a separate payout calculator would require changes to that calculator whenever a new prize type was introduced.

Strategies now receive both original slots and precomputed spin statistics, and encapsulate their prize-specific monetary entitlement calculations. Existing strategies continue to use the precomputed statistics for constant-time eligibility evaluation; future strategies may inspect original slots when additional information is needed.

The payout calculator is responsible for generic financial processing: available funds, cash payouts, and free-play compensation. This separates prize-specific rules from generic financial processing and reduces the number of existing components that must change when introducing a prize type.

Future strategies that inspect slots may introduce additional traversals. New prize types still require registration and an appropriate `PrizeType` value, and precedence remains the responsibility of application-level registration. The evaluator returns the selected strategy rather than only its prize type, avoiding a second strategy lookup.

## Prize Entitlement and Payout Processing

Prize strategies calculate the full entitlement; the generic payout calculator applies available-float limits and converts non-jackpot shortfalls into free plays. It does not require `PrizeType`, because these financial steps apply to any entitlement regardless of its originating rule.

The jackpot strategy returns the entire available float as its entitlement, so its payout has no shortfall and cannot generate free-play compensation. The payout calculator remains independent of prize strategies and does not update machine state, consume free plays, or perform payout orchestration.

## Game Engine Responsibilities

`GameEngine` coordinates a single play by applying paid-play or free-play accounting, generating and analysing slots, selecting the first matching prize strategy, calculating entitlement, and delegating generic payout processing. It returns the resulting balances in `SpinResult` without mutating the supplied configuration or machine state.

Float and free-play accounting remain in the engine because they are part of the play workflow, while random generation, analysis, prize selection, and payout conversion remain independent domain responsibilities. The engine uses exact arithmetic when crediting free plays to prevent silent balance overflow.

## Spin Result Consistency

`SpinResult` validates that a completed play is internally consistent: fields are present and within their monetary or balance ranges, payouts do not exceed entitlement, paid and free plays have the appropriate charge, and a no-prize outcome has no associated reward.

This validation does not re-evaluate slots, prizes, payouts, or state transitions. Those calculations remain the responsibility of the generator, analyser, prize strategies, payout calculator, and `GameEngine`; the record only protects consumers from an inconsistent completed result.

## Randomness

`SecureRandom` is the production random number generator for independent slot outcomes. `ThreadLocalRandom` was considered, but unpredictability is more relevant than maximum generation throughput for a financially rewarded game. `SpinGenerator` depends on the `RandomGenerator` interface to support deterministic tests, and Spring wires a `SecureRandom` implementation at the application boundary.

## In-Memory State and Concurrency

`MachineService` holds one machine configuration and state in memory. Its `play`, `getMachine`, and `configure` methods are synchronised so that float updates and free-play consumption are atomic within a single application instance. This serialises operations and prioritises financial correctness over throughput for the assessment scope.

The machine is initialised when the service is created with these defaults:

- Slots: 4.
- Colours: black, white, green, yellow.
- Adjacency threshold: 2.
- Play cost: 1.00.
- Starting float: 100.00.
- Outstanding free plays: 0.

State resets when the application restarts. Database persistence, audit history, multiple machines, cross-instance locking, and configuration caching remain future work.

## REST API and Validation

The implemented endpoints are:

- `POST /api/machine/play`
- `GET /api/machine`
- `PUT /api/machine/configuration`

The play response distinguishes generated slots, outcome, free-play usage, amount charged, original prize entitlement, actual cash payout, new free plays, remaining free plays, and remaining float.

`MachineConfigurationRequest` uses Jakarta Bean Validation for required request fields and basic ranges. The domain model remains authoritative for colour normalisation and uniqueness, relational configuration rules, and monetary precision. `MachineConfigurationResponse`, `MachineResponse`, and `SpinResponse` map domain values directly at the REST boundary.

`ApiExceptionHandler` returns RFC 9457 `ProblemDetail` responses: 400 for field validation, malformed content, and domain configuration failures; 409 for reconfiguration with outstanding free plays; and a sanitised 500 for unexpected failures. Standard 404 and 405 statuses are preserved.

Idempotency keys were considered but deferred to keep the implementation focused on core requirements, because the application simulates a game without an external payment provider. A retry after a lost response could therefore create another spin; request deduplication is an important consideration for a production payment-backed system.

## Testing

JUnit tests currently cover domain validation and game logic, `MachineService` state transitions and failure preservation, synchronised concurrent plays, REST endpoints, request validation, and exception handling. MockMvc tests start the Spring application context and exercise the production wiring. Tests use deterministic spin generation where outcomes are asserted.

Persistence integration tests, Testcontainers, and CI automation remain future work.

## Technology and Deployment

The implemented technology stack is Java 21, Spring Boot 4.2.0, Maven Wrapper, Spring Web, Jakarta Validation, SLF4J, JUnit, Mockito, and MockMvc.

Spring Boot 3.x was considered, but Spring Initializr offered stable Spring Boot 4.x releases at project setup, so 4.2.0 was selected. Lombok was rejected to minimise dependencies and use native Java features.

The Dockerfile uses a multi-stage Java 21 build: it runs `./mvnw verify` while creating the image, then runs the packaged application in a Java 21 JRE container as a non-root user. The image build, container startup, and manual API smoke tests have been verified successfully.

Persistence, generated API documentation, and CI remain future work. The supported verification commands are `./mvnw verify` and `.\mvnw.cmd verify` on Windows.

## Observability

SLF4J logging provides visibility into machine initialisation, play outcomes, payouts, configuration changes and unexpected errors.
