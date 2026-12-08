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
| `hotfix` | JUnit tests and Jacoco/Surefire reports (Step 3) | Active; created by Pair 2 from `develop` |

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

The JUnit 6 suite implements the test-case design of Step 2
([`docs/ISO2-2026-Grupo3A103-Testing-P3.pdf`](docs/ISO2-2026-Grupo3A103-Testing-P3.pdf)):

- **Section 6 - Each use:** every unit is exercised at least once (`EU` cases).
- **Section 7 - Pairwise:** full pairwise sets exactly as designed (`PW` cases).
- **Section 8 - Decision coverage:** every decision is evaluated true and false (`DC` cases).
- **Section 5** is an analytical count of the maximum number of combinations, so it
  does not produce executable tests.
- **Section 9 (MC/DC)** is intentionally **not** implemented: Step 3 only requires
  sections 6-8.

All test names, display names and comments are in English. The `Main` class is not
tested because it only wires the UI and the domain.

### Test cases by unit

| Unit | Method under test | EU | PW | DC | Total |
|------|-------------------|----|----|----|-------|
| U1 | `SensorData` constructor | 22 | 162 | 4 | 188 |
| U2 | `IrrigationAdvisor.recommend` | 12 | 67 | 7 | 86 |
| U3 | `IrrigationAdvisor.standardWatering` | 12 | 67 | 3 | 82 |
| U4 | `IrrigationAdvisor.isCriticalWatering` | 12 | 12 | 2 | 26 |
| U5 | `IrrigationAdvisor.isEmergencyDrainage` | 12 | 67 | 2 | 81 |
| U6 | `IrrigationAdvisor.isDoNotWater` | 12 | 23 | 2 | 37 |
| U7 | `IrrigationAdvisor.isHeavyWatering` | 12 | 67 | 2 | 81 |
| U8 | `IrrigationAdvisor.isLightWatering` | 12 | 67 | 2 | 81 |
| U9 | `IrrigationAdvisor.isPeakHour` | 9 | 9 | 2 | 20 |
| U10-U14 | `ConsoleUI` | 38 | - | 3 | 41 |
| | **Total** | | | | **723** |

Units with a single variable (U4, U9) reuse the each-use set for pairwise coverage,
and the `ConsoleUI` pairwise set is the same as section 6 (section 7.5 of the design).

### Test files

| File | Units |
|------|-------|
| `src/test/java/es/uclm/esi/iso2/irrigation/domain/SensorDataTest.java` | U1 |
| `src/test/java/es/uclm/esi/iso2/irrigation/domain/IrrigationAdvisorRecommendTest.java` | U2 |
| `src/test/java/es/uclm/esi/iso2/irrigation/domain/IrrigationAdvisorRulesTest.java` | U3-U9 |
| `src/test/java/es/uclm/esi/iso2/irrigation/ui/ConsoleUITest.java` | U10-U14 |
| `src/test/java/es/uclm/esi/iso2/irrigation/support/TestData.java` | Shared test data (`EU`, `PW`, `DC` identifiers) |

### Results

```bash
mvn clean verify
```

- Surefire: **723 tests, 0 failures, 0 errors, 0 skipped**.
- Jacoco: **100 % line coverage (85/85)** and **100 % branch coverage (64/64)**.

| Class | Lines | Branches |
|-------|-------|----------|
| `SensorData` | 16/16 | 14/14 |
| `IrrigationAdvisor` | 27/27 | 44/44 |
| `Recommendation` | 12/12 | - |
| `InvalidSensorDataException` | 2/2 | - |
| `ConsoleUI` | 28/28 | 6/6 |
| **Total (Main excluded)** | **85/85** | **64/64** |

- Surefire results: `target/surefire-reports/`
- Jacoco coverage report: `target/site/jacoco/index.html`

### Coverage check (80 %)
```bash
mvn clean verify
```
The `jacoco:check` goal runs in the `verify` phase and **fails the build** if line or
branch coverage is below **80 %**. `Main` is excluded from coverage because it only
wires the UI and the domain and contains no business logic.

### Cross-check with section 10 of the Step 2 design

The Step 2 PDF is kept unchanged because it is the design deliverable of Pair 1.
Its section 10 ("Comments on the results") is cross-checked against the Step 3
implementation:

| Claim or remark in section 10 | Step 3 result |
|-------------------------------|---------------|
| `recommend`: 12 each-use cases, 67 pairwise cases, 7 decision-coverage cases | Confirmed: `EU1-EU12`, `PW1-PW67`, `DC5-DC11` |
| Each use reaches the 7 decisions and the 7 possible results | Confirmed by the `EU` set |
| Pairwise reaches the 7 decisions | Confirmed; all 7 results also appear in `PW1-PW66` |
| Pairwise reaches 14 of 16 dominant conditions | Not re-derived: the dominance analysis belongs to MC/DC, which is out of Step 3 scope |
| MC/DC needs 14 cases | Not implemented: Step 3 only requires sections 6-8 |
| 1. The README gap table omits moisture = 40 without rain and temperature <= 25 | Fixed in the gap table above |
| 2. `readDouble` accepts `NaN` and `SensorData` rejects it later | Confirmed and covered: `U10 acceptsNaN` and the U1 invalid cases |
| 3. `readTime` accepts seconds | Confirmed and covered: the `13:45:30` case of U12 |
| 4. `readYesNo` accepts `s` | Confirmed and covered: the `s` case of U11 |
| 5. `null` is controlled in `recommend` but not in the other public methods | Confirmed and covered: `IllegalArgumentException` in U2, `NullPointerException` in U3-U9 |
| 6. End of input raises `NoSuchElementException` | Confirmed and covered in U10, U11 and U12 |

Note: 100 % JaCoCo line/branch coverage is **not** evidence of MC/DC; it only shows
that every line and branch was executed by the suite.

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
   | moisture = 40, no rain, temperature <= 25 | moisture 40 %, 20 C, no rain | `NO_ACTION` |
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
