# ISO2-2026-Grupo3A103-Testing-P3
ISO2 Testing Part - Grupo 3A1.03 - Problem 3: Greenhouse Irrigation Controller

Command-line application that recommends a greenhouse irrigation action based on
soil moisture, ambient temperature, rain forecast and time of day.

---

## Team & responsibilities

| Step | Task | Pair | Members |
|------|------|------|---------|
| Step 1 | Implementation of the program | Pair 3 | Pablo Chacón Aranda and Víctor Moreno Mérida |
| Step 2 | Test case design (theoretical exercise) | Pair 1 | Luis Dueñas Recuero and Hamdi Al-Naqeeb |
| Step 3 | Test implementation in JUnit (lab project) | Pair 2 | Álvaro Desdentado Fernández and Marcos Sobrino García-Villaraco |

## Branches

| Branch | Purpose | Status |
|--------|---------|--------|
| `feature/step1-implementation` | Program implementation (Step 1) | Integrated into `develop` through Pull Request #1 |
| `develop` | Main development branch, contains the implementation once PR #1 is merged | Active |
| `hotfix` | JUnit tests and Jacoco/Surefire reports (Step 3) | To be created by Pair 2 from `develop` |

---

## Continuous Integration
Every push and pull request to `main` or `develop` runs `mvn -B verify` on GitHub
Actions with JDK 21 (`.github/workflows/maven.yml`). Pull requests must not be
merged with a failing (red) build.

## Design decisions
All design decisions and assumptions are recorded as ADR entries in
[`DECISIONS.md`](DECISIONS.md).

## Requirements
- Java 21 (JDK 21)
- Maven 3.9 or later
- JUnit 6 (`org.junit.jupiter:junit-jupiter:6.1.3`, fixed version as in the course slides)

## Build & run
```bash
mvn clean package     # compile and package
mvn exec:java         # run the console application
```

### Example session
```
Soil moisture (%): 15
Temperature (C): 30
Rain forecast in next 24h? (y/n): n
Current time (HH:mm): 10:30
Recommendation: Heavy Watering
```

## Tests & reports (Step 3)
```bash
mvn clean test
```
- Surefire results: `target/surefire-reports/`
- Jacoco coverage report: `target/site/jacoco/index.html`

### Coverage check (80 %)
```bash
mvn clean verify
```
The `jacoco:check` goal runs in the `verify` phase and **fails the build** if line or
branch coverage is below **80 %**. `Main` is excluded from coverage because it only
wires the UI and the domain and contains no business logic. While there are no tests
yet, Jacoco skips the check (no execution data); it becomes effective as soon as the
tests of Step 3 are added.

---

## Architecture

```
src/main/java/es/uclm/esi/iso2/irrigation/
├── Main.java                          -> wires UI and domain
├── domain/
│   ├── IrrigationAdvisor.java         -> business rules (method under test)
│   ├── SensorData.java                -> validated, immutable input data
│   ├── Recommendation.java            -> possible outputs (enum)
│   └── InvalidSensorDataException.java
└── ui/
    └── ConsoleUI.java                 -> console input/output only
```

Design principles applied (SOLID):
- **Single Responsibility:** each class has one job (validation in `SensorData`,
  rules in `IrrigationAdvisor`, I/O in `ConsoleUI`).
- **Domain decoupled from UI:** `IrrigationAdvisor` never uses `Scanner` or
  `System.out`, so it can be tested without a console.
- **Dependency injection:** `ConsoleUI` receives its `Scanner` and `PrintStream`
  in the constructor, so it can also be tested with simulated input.
- **Validation at construction:** an invalid `SensorData` object can never exist.

---

## Business rules

Main method: `Recommendation IrrigationAdvisor.recommend(SensorData data)`

Rules are evaluated in this priority order (the first one that matches wins):

| # | Condition | Result |
|---|-----------|--------|
| R1 | moisture < 10 | `CRITICAL_WATERING` (always, even in peak hours) |
| R2 | moisture > 60 AND temperature < 5 | `EMERGENCY_DRAINAGE` |
| R3 | moisture < 40 AND rain forecast | `DO_NOT_WATER` |
| R4 | moisture < 20 AND temperature > 25 AND no rain | `HEAVY_WATERING` |
| R5 | 20 <= moisture <= 40 AND temperature > 25 AND no rain | `LIGHT_WATERING` |
| R6 | (R4 or R5) AND time in [12:00, 16:00) | `POSTPONE_WATERING` |
| -  | none of the above | `NO_ACTION` |

### Assumptions (ambiguities in the statement)
1. **Critical watering has the highest priority over every other rule**, since the
   statement says it must run even during peak solar hours. This includes rain:
   with moisture < 10 % and rain forecast, the result is `CRITICAL_WATERING`, not
   `DO_NOT_WATER`. Reason: below 10 % the plants are at immediate risk, and a forecast
   does not guarantee the rain will arrive in time (it may be up to 24 h away).
2. **Emergency drainage goes before the watering rules**: it protects the plants
   from freezing and cannot overlap with them (it needs moisture > 60 %).
3. **Rain cancels watering**: if rain is forecast and moisture < 40 %, the system
   does not water.
4. **Peak hours only postpone standard watering** (Heavy/Light). They do not
   affect Critical Watering, Emergency Drainage or Do Not Water.
5. **Boundaries:** 20 % and 40 % belong to Light Watering; 12:00 is inside peak
   hours and 16:00 is outside.
6. **Gaps in the statement return `NO_ACTION`.** Any combination that matches no rule
   returns `NO_ACTION`. The cases not covered by the statement are:

   | Case | Example | Result |
   |------|---------|--------|
   | 10 <= moisture < 40, no rain, temperature <= 25 | moisture 15 %, 20 C, no rain | `NO_ACTION` |
   | 40 < moisture <= 60 (any temperature, any rain) | moisture 50 %, 30 C | `NO_ACTION` |
   | moisture > 60 and temperature >= 5 | moisture 70 %, 10 C | `NO_ACTION` |
   | moisture = 40 with rain (rule R3 needs < 40, R5 needs no rain) | moisture 40 %, rain | `NO_ACTION` |

   In particular, with **moisture between 10 % and 20 % and temperature <= 25 C**
   (and no rain), Heavy Watering does not apply because it requires temperature > 25 C,
   so the result is `NO_ACTION`. The statement only defines watering for hot
   conditions, so we do not invent extra rules.

### Input validation
| Variable | Type | Valid range | Otherwise |
|----------|------|-------------|-----------|
| Soil moisture | `double` (%) | 0 - 100 | `InvalidSensorDataException` |
| Temperature | `double` (C) | -50 - 60 | `InvalidSensorDataException` |
| Rain forecast | `boolean` | true / false | - |
| Time | `LocalTime` | not null | `InvalidSensorDataException` |

`NaN` values are also rejected. Passing `null` to `recommend()` throws
`IllegalArgumentException`. Wrong input formats in the console (letters, bad
time format) are handled by `ConsoleUI`, which asks again.
