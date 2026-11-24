# Architectural Decisions - ISO2-2026-Grupo3A103-Testing-P3

Problem 3: Greenhouse Irrigation Controller. Step 1 (implementation) by Pair 3.

## D-001 · Layered structure: domain decoupled from the UI
Date: 23/11/2026 · Step: 1 · Pair: 3
Context: the statement asks for a command-line application whose code must be easy to test in Steps 2 and 3.
Decision: two packages, `domain` (business rules, data and exceptions) and `ui` (console input/output). `Main` only wires them.
Alternatives: a single class with `Scanner` and the rules together (rejected: it cannot be tested without a console).
Rationale: SOLID (Single Responsibility, Dependency Injection of `Scanner`/`PrintStream` in `ConsoleUI`).
Consequences: `IrrigationAdvisor` can be tested with plain JUnit, without simulating input.

## D-002 · One method per business rule
Date: 23/11/2026 · Step: 1 · Pair: 3
Context: Steps 2 and 3 require decision coverage and MC/DC.
Decision: each rule (R1-R6) is a public method (`isCriticalWatering`, `isEmergencyDrainage`, `isDoNotWater`, `isHeavyWatering`, `isLightWatering`, `isPeakHour`); `recommend()` only applies them in priority order.
Alternatives: one method with all the `if` statements chained (rejected: to reach a rule, every previous one must be false, which constrains the MC/DC test values).
Rationale: each decision can be tested in isolation.
Consequences: more methods to test, but each one is trivial.

## D-003 · Validation in the constructor of `SensorData`
Date: 23/11/2026 · Step: 1 · Pair: 3
Context: the statement recommends encapsulated data and appropriate exceptions.
Decision: `SensorData` is immutable and throws `InvalidSensorDataException` if moisture is outside 0-100 %, temperature outside -50 to 60 C, any value is NaN, or the time is null.
Alternatives: validating in `IrrigationAdvisor` (rejected: invalid objects could exist).
Rationale: an invalid `SensorData` can never be created.
Consequences: `recommend()` only has to check for `null` (`IllegalArgumentException`).

## D-004 · Rule priority (first match wins)
Date: 23/11/2026 · Step: 1 · Pair: 3
Context: the statement does not define what happens when several rules apply.
Decision: R1 Critical Watering > R2 Emergency Drainage > R3 Do Not Water > R4 Heavy / R5 Light Watering, and R6 postpones R4/R5 during peak hours.
Rationale:
- R1 first: the statement says it runs even in peak hours. With moisture < 10 % and rain forecast the result is Critical Watering, because the plants are at immediate risk and the rain may arrive up to 24 h later.
- R2 cannot overlap with R1, R3, R4 or R5 (it needs moisture > 60 %).
- R3 before R4/R5: watering is pointless if rain is coming.
- R6 only affects standard watering (Heavy/Light), as the statement says "standard watering cycles".
Consequences: the result is always unique (no ambiguity).

## D-005 · Boundary values
Date: 23/11/2026 · Step: 1 · Pair: 3
Context: the statement uses "between 20 % and 40 %" and "12:00 PM to 4:00 PM" without saying if the limits are included.
Decision: 20 % and 40 % belong to Light Watering; peak hours are [12:00, 16:00): 12:00 included, 16:00 excluded.
Rationale: "between" read as inclusive; a time interval read as half-open so 16:00 is already outside the peak.
Consequences: these limits are the key boundary values for Step 2.

## D-006 · Cases not covered by the statement return NO_ACTION
Date: 23/11/2026 · Step: 1 · Pair: 3
Context: some input combinations match no rule.
Decision: they return `NO_ACTION`. Examples: moisture 10-40 % with temperature <= 25 C and no rain; moisture 40-60 %; moisture > 60 % with temperature >= 5 C; moisture exactly 40 % with rain.
Alternatives: inventing extra rules (rejected: not in the statement, overengineering).
Consequences: the full list of gaps is in the README.

## D-007 · Java 21, JUnit 6.1.3 and 80 % coverage check
Date: 23/11/2026 · Step: 1 · Pair: 3
Context: the course slides use Java 21 and `junit-jupiter` 6.1.3 with fixed versions; the Testing statement requires at least 80 % coverage.
Decision: `maven.compiler.release` 21, JUnit 6.1.3, Surefire 3.5.5, JaCoCo 0.8.14 with a `check` rule (line and branch coverage >= 80 %) in the `verify` phase. `Main` is excluded from coverage (wiring only). CI on GitHub Actions runs `mvn -B verify`.
Consequences: the build fails in Step 3 if coverage is below 80 %, so the requirement is enforced automatically.
