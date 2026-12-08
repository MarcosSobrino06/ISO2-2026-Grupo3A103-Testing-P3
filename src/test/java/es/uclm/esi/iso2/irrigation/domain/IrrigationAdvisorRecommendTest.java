package es.uclm.esi.iso2.irrigation.domain;

import es.uclm.esi.iso2.irrigation.support.TestData.RecommendCase;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit U2: {@link IrrigationAdvisor#recommend(SensorData)}.
 *
 * <p>Implements the test cases designed in the Step 2 document for sections 6,
 * 7 and 8: each use (EU1-EU12), pairwise coverage (PW1-PW67) and decision
 * coverage (DC5-DC11).</p>
 */
@DisplayName("U2 - IrrigationAdvisor.recommend")
class IrrigationAdvisorRecommendTest {

    private final IrrigationAdvisor advisor = new IrrigationAdvisor();

    private static SensorData sensor(RecommendCase c) throws InvalidSensorDataException {
        return new SensorData(c.moisture(), c.temperature(), c.rain(), c.time());
    }

    @Nested
    @DisplayName("Section 6 - Each use (EU cases)")
    class EachUse {

        @ParameterizedTest(name = "{0}")
        @MethodSource("es.uclm.esi.iso2.irrigation.support.TestData#recommendEachUse")
        @DisplayName("Returns the expected recommendation")
        void returnsExpectedRecommendation(RecommendCase c) throws Exception {
            assertEquals(c.expected(), advisor.recommend(sensor(c)), c.id());
        }

        @Test
        @DisplayName("EU12 null data throws IllegalArgumentException")
        void nullData() {
            assertThrows(IllegalArgumentException.class, () -> advisor.recommend(null));
        }
    }

    @Nested
    @DisplayName("Section 7 - Pairwise (PW cases)")
    class Pairwise {

        @ParameterizedTest(name = "{0}")
        @MethodSource("es.uclm.esi.iso2.irrigation.support.TestData#recommendPairwise")
        @DisplayName("Returns the expected recommendation")
        void returnsExpectedRecommendation(RecommendCase c) throws Exception {
            assertEquals(c.expected(), advisor.recommend(sensor(c)), c.id());
        }

        @Test
        @DisplayName("PW67 null data throws IllegalArgumentException")
        void nullData() {
            assertThrows(IllegalArgumentException.class, () -> advisor.recommend(null));
        }
    }

    @Nested
    @DisplayName("Section 8 - Decision coverage (DC cases)")
    class DecisionCoverage {

        @ParameterizedTest(name = "{0}")
        @MethodSource("es.uclm.esi.iso2.irrigation.support.TestData#recommendDecision")
        @DisplayName("D4 to D10 are true and false at least once")
        void coversDecisions(RecommendCase c) throws Exception {
            assertEquals(c.expected(), advisor.recommend(sensor(c)), c.id());
        }

        @Test
        @DisplayName("DC5 null data throws IllegalArgumentException")
        void nullData() {
            assertThrows(IllegalArgumentException.class, () -> advisor.recommend(null));
        }
    }
}
