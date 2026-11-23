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

| Branch | Purpose |
|--------|---------|
| `develop` | Program implementation (Step 1) |
| `hotfix` | JUnit tests and Jacoco/Surefire reports (Step 3), created from `develop` |

---

## Requirements
- Java 17 or later
- Maven 3.8 or later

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
- Jacoco coverage report: `target/site/jacoco/index.html` (minimum required: 80 %)

---

## Architecture

```
src/main/java/es/uclm/iso2/irrigation/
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
1. **Critical watering has the highest priority**, since the statement says it
   must run even during peak solar hours.
2. **Emergency drainage goes before the watering rules**: it protects the plants
   from freezing and cannot overlap with them (it needs moisture > 60 %).
3. **Rain cancels watering**: if rain is forecast and moisture < 40 %, the system
   does not water.
4. **Peak hours only postpone standard watering** (Heavy/Light). They do not
   affect Critical Watering, Emergency Drainage or Do Not Water.
5. **Boundaries:** 20 % and 40 % belong to Light Watering; 12:00 is inside peak
   hours and 16:00 is outside.
6. **Gaps in the statement** (moisture 40-60 %, temperature 5-25 C with no other
   rule matching) return `NO_ACTION`.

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
