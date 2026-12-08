# AI Usage Log

## Initial Project Setup

AI was used to assist with minor project housekeeping, including reviewing Git exclusions, README formatting and Maven build verification. AI also assisted with populating the engineering decision log based on requirements and architectural discussions.

## Random Number Generation

AI was used to explore three alternative approaches to implementing random number generation:

- Instantiate `SecureRandom` directly within `SpinGenerator`.
- Inject `SecureRandom` through the constructor.
- Inject the standard Java `RandomGenerator` interface through the constructor.

After reviewing the alternatives and challenging the distinction between dependency injection and interface-based design, I selected the third approach.

`SecureRandom` is the production random number generator, while `SpinGenerator` depends on the interface to allow deterministic testing and avoid coupling to a concrete implementation. Spring wires `SecureRandom` at the application boundary.

I confirmed the suitability of this approach with AI before proceeding with implementation.

## Configuration Unit Testing

AI was used to generate unit tests against the agreed configuration rules and boundary conditions.

The initial test execution identified three failures relating to colour normalisation. These highlighted discrepancies between the intended behaviour and the existing implementation.

I confirmed the intended behaviour and instructed AI to correct the production implementation without modifying the existing tests or assertions. Following these changes, all 30 tests passed.

## Documentation Maintenance

AI was used to consolidate engineering discussions and agreed architectural trade-offs into the project documentation. This included documenting deliberately deferred functionality and potential future improvements, ensuring that the reasoning behind these decisions was captured throughout development.

## Prize Strategy Architecture Refinement

The initial AI-proposed strategy architecture separated prize eligibility from monetary entitlement calculations, with the latter intended to be handled by a centralised payout calculator.

During my architectural review, I identified two limitations with this approach:

- Introducing new prize conditions could require modifications to the existing spin analyser.
- Introducing new prize types could require modifications to a centralised payout calculator.

I challenged the original proposal, discussed alternative approaches with AI and decided to refine the architecture so that individual strategies have access to both the original slots and precomputed statistics, and encapsulate their own prize-specific monetary entitlement calculations.

I instructed Codex to refactor the implementation accordingly, retaining the performance benefits of the original design while improving extensibility and reducing coupling between components.

## Payout Processing and Game Engine

AI was used to explore the separation of prize entitlement calculations from cash payouts and free-play compensation.

Following architectural discussions, I agreed that the payout calculator should remain independent of individual prize types and that float management and free-play redemption should be coordinated within the GameEngine rather than introducing additional management components.

I instructed Codex to implement the agreed design and generate automated tests. I subsequently reviewed the implementation, including financial calculations, state transitions, overflow protection and test coverage.

## Domain Model Validation

AI was used to explore defensive validation within SpinResult, including individual field validation and cross-field financial consistency.

After reviewing the proposed validation rules, I agreed to enforce both levels of validation while avoiding duplication of prize calculations and game-state transition logic.

Codex assisted with implementing these rules, generating automated tests and performing a pre-commit review of the domain implementation.

## REST API Implementation

AI was used to explore the REST API structure, DTO mapping, request validation and centralised exception handling.

I opted for a thin controller, a service responsible for managing machine state, and a domain layer independent of Spring. In-memory state management was retained to keep the implementation focused, with synchronised service methods protecting state transitions against concurrent requests.

AI assisted with implementation, reviewing state transitions, identifying potential concurrency issues, developing integration tests and adding application-level logging.

I reviewed the resulting implementation and verified the API through automated tests and manual HTTP requests, including invalid configuration, insufficient float, free-play redemption and reconfiguration conflicts.

## Docker Packaging

AI assisted with generating the Docker packaging. The initial approach skipped automated tests during the image build, which I changed to run Maven verification given the absence of a separate CI pipeline. The Docker image was successfully built and verified through manual API smoke tests.
