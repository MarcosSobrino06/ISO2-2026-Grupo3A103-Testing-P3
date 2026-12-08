package es.uclm.esi.iso2.irrigation.domain;

import es.uclm.esi.iso2.irrigation.support.TestData.Input;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static es.uclm.esi.iso2.irrigation.support.TestData.sensorDecision;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit U1: {@link SensorData} constructor.
 *
 * <p>Implements the test cases designed in the Step 2 document for sections 6,
 * 7 and 8: each use (EU1-EU11 and EU13-EU23), pairwise coverage (PW1-PW66 plus
 * the 96 invalid combinations of section 7.3) and decision coverage (DC1-DC4).</p>
 */
@DisplayName("U1 - SensorData constructor")
class SensorDataTest {

    private static final String DATA = "es.uclm.esi.iso2.irrigation.support.TestData#";

    @Nested
    @DisplayName("Section 6 - Each use (EU cases)")
    class EachUse {

        @ParameterizedTest(name = "{0}")
        @MethodSource(DATA + "sensorEachUseValid")
        @DisplayName("Creates the object and the getters return the same values")
        void createsObject(Input c) throws Exception {
            SensorData data = new SensorData(c.moisture(), c.temperature(), c.rain(), c.time());

            assertAll(
                    () -> assertEquals(c.moisture(), data.getSoilMoisture()),
                    () -> assertEquals(c.temperature(), data.getTemperature()),
                    () -> assertEquals(c.rain(), data.isRainForecast()),
                    () -> assertEquals(c.time(), data.getTime()));
        }

        @ParameterizedTest(name = "{0}")
        @MethodSource(DATA + "sensorEachUseInvalid")
        @DisplayName("Rejects invalid data with InvalidSensorDataException")
        void rejectsInvalidData(Input c) {
            assertThrows(InvalidSensorDataException.class,
                    () -> new SensorData(c.moisture(), c.temperature(), c.rain(), c.time()));
        }
    }

    @Nested
    @DisplayName("Section 7 - Pairwise (PW cases)")
    class Pairwise {

        @ParameterizedTest(name = "{0}")
        @MethodSource(DATA + "sensorPairwiseValid")
        @DisplayName("Valid combinations create the object")
        void createsObject(Input c) throws Exception {
            SensorData data = new SensorData(c.moisture(), c.temperature(), c.rain(), c.time());

            assertAll(
                    () -> assertEquals(c.moisture(), data.getSoilMoisture()),
                    () -> assertEquals(c.temperature(), data.getTemperature()),
                    () -> assertEquals(c.rain(), data.isRainForecast()),
                    () -> assertEquals(c.time(), data.getTime()));
        }

        @ParameterizedTest(name = "{0}")
        @MethodSource(DATA + "sensorPairwiseInvalid")
        @DisplayName("Every invalid combination throws InvalidSensorDataException")
        void rejectsInvalidData(Input c) {
            assertThrows(InvalidSensorDataException.class,
                    () -> new SensorData(c.moisture(), c.temperature(), c.rain(), c.time()));
        }
    }

    @Nested
    @DisplayName("Section 8 - Decision coverage (DC cases)")
    class DecisionCoverage {

        static Stream<Arguments> decisionCases() {
            return sensorDecision().map(c -> Arguments.of(c, "DC1".equals(c.id())));
        }

        @ParameterizedTest(name = "{0}")
        @MethodSource("decisionCases")
        @DisplayName("D1, D2 and D3 are true and false at least once")
        void coversDecisions(Input c, boolean valid) throws Exception {
            if (valid) {
                SensorData data = new SensorData(c.moisture(), c.temperature(), c.rain(), c.time());
                assertEquals(c.time(), data.getTime());
            } else {
                assertThrows(InvalidSensorDataException.class,
                        () -> new SensorData(c.moisture(), c.temperature(), c.rain(), c.time()));
            }
        }
    }
}
