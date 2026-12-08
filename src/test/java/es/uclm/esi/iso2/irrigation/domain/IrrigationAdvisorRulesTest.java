package es.uclm.esi.iso2.irrigation.domain;

import es.uclm.esi.iso2.irrigation.support.TestData.RuleCase;
import es.uclm.esi.iso2.irrigation.support.TestData.TimeCase;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Units U3-U9: the public rule methods of {@link IrrigationAdvisor}.
 *
 * <p>The Step 2 document tests these methods directly because some conditions
 * of D9 and D10 cannot be reached through {@code recommend}. The test cases
 * come from sections 6, 7 and 8 (EU, PW and DC cases).</p>
 */
@DisplayName("U3-U9 - IrrigationAdvisor rule methods")
class IrrigationAdvisorRulesTest {

    private static final String DATA = "es.uclm.esi.iso2.irrigation.support.TestData#";

    private final IrrigationAdvisor advisor = new IrrigationAdvisor();

    private static SensorData sensor(RuleCase c) throws InvalidSensorDataException {
        return new SensorData(c.moisture(), c.temperature(), c.rain(), c.time());
    }

    private static SensorData sensor(double moisture, double temperature, boolean rain)
            throws InvalidSensorDataException {
        return new SensorData(moisture, temperature, rain, LocalTime.NOON);
    }

    @Nested
    @DisplayName("U3 - standardWatering")
    class StandardWatering {

        @ParameterizedTest(name = "{0}")
        @MethodSource(DATA + "ruleEachUse")
        @DisplayName("Section 6 - Each use")
        void eachUse(RuleCase c) throws Exception {
            assertEquals(c.standard(), advisor.standardWatering(sensor(c)), c.id());
        }

        @Test
        @DisplayName("Each use - null data throws NullPointerException")
        void eachUseNull() {
            assertThrows(NullPointerException.class, () -> advisor.standardWatering(null));
        }

        @ParameterizedTest(name = "{0}")
        @MethodSource(DATA + "rulePairwiseStandard")
        @DisplayName("Section 7 - Pairwise")
        void pairwise(RuleCase c) throws Exception {
            assertEquals(c.standard(), advisor.standardWatering(sensor(c)), c.id());
        }

        @Test
        @DisplayName("Pairwise - null data throws NullPointerException")
        void pairwiseNull() {
            assertThrows(NullPointerException.class, () -> advisor.standardWatering(null));
        }

        @ParameterizedTest(name = "moisture={0}, temperature={1}, rain={2} -> {3}")
        @CsvSource({
                "19.99, 25.01, false, HEAVY_WATERING",
                "20,    25.01, false, LIGHT_WATERING",
                "40.01, 25.01, false, NO_ACTION"
        })
        @DisplayName("Section 8 - Decision coverage: D9 and D10 true and false")
        void decisionCoverage(double moisture, double temperature, boolean rain, Recommendation expected)
                throws Exception {
            assertEquals(expected, advisor.standardWatering(sensor(moisture, temperature, rain)));
        }
    }

    @Nested
    @DisplayName("U4 - isCriticalWatering")
    class CriticalWatering {

        @ParameterizedTest(name = "{0}")
        @MethodSource(DATA + "ruleEachUse")
        @DisplayName("Section 6 - Each use")
        void eachUse(RuleCase c) throws Exception {
            assertEquals(c.critical(), advisor.isCriticalWatering(sensor(c)), c.id());
        }

        @Test
        @DisplayName("Each use - null data throws NullPointerException")
        void eachUseNull() {
            assertThrows(NullPointerException.class, () -> advisor.isCriticalWatering(null));
        }

        @ParameterizedTest(name = "{0}")
        @MethodSource(DATA + "ruleEachUse")
        @DisplayName("Section 7 - Pairwise (single variable: same set as each use)")
        void pairwise(RuleCase c) throws Exception {
            assertEquals(c.critical(), advisor.isCriticalWatering(sensor(c)), c.id());
        }

        @Test
        @DisplayName("Pairwise - null data throws NullPointerException")
        void pairwiseNull() {
            assertThrows(NullPointerException.class, () -> advisor.isCriticalWatering(null));
        }

        @ParameterizedTest(name = "moisture={0} -> {1}")
        @CsvSource({"9.99, true", "10, false"})
        @DisplayName("Section 8 - Decision coverage: D5 true and false")
        void decisionCoverage(double moisture, boolean expected) throws Exception {
            assertEquals(expected, advisor.isCriticalWatering(sensor(moisture, 20, false)));
        }
    }

    @Nested
    @DisplayName("U5 - isEmergencyDrainage")
    class EmergencyDrainage {

        @ParameterizedTest(name = "{0}")
        @MethodSource(DATA + "ruleEachUse")
        @DisplayName("Section 6 - Each use")
        void eachUse(RuleCase c) throws Exception {
            assertEquals(c.drainage(), advisor.isEmergencyDrainage(sensor(c)), c.id());
        }

        @Test
        @DisplayName("Each use - null data throws NullPointerException")
        void eachUseNull() {
            assertThrows(NullPointerException.class, () -> advisor.isEmergencyDrainage(null));
        }

        @ParameterizedTest(name = "{0}")
        @MethodSource(DATA + "rulePairwiseDrainage")
        @DisplayName("Section 7 - Pairwise")
        void pairwise(RuleCase c) throws Exception {
            assertEquals(c.drainage(), advisor.isEmergencyDrainage(sensor(c)), c.id());
        }

        @Test
        @DisplayName("Pairwise - null data throws NullPointerException")
        void pairwiseNull() {
            assertThrows(NullPointerException.class, () -> advisor.isEmergencyDrainage(null));
        }

        @ParameterizedTest(name = "moisture={0}, temperature={1} -> {2}")
        @CsvSource({"60.01, 4.99, true", "60, 4.99, false"})
        @DisplayName("Section 8 - Decision coverage: D6 true and false")
        void decisionCoverage(double moisture, double temperature, boolean expected) throws Exception {
            assertEquals(expected, advisor.isEmergencyDrainage(sensor(moisture, temperature, false)));
        }
    }

    @Nested
    @DisplayName("U6 - isDoNotWater")
    class DoNotWater {

        @ParameterizedTest(name = "{0}")
        @MethodSource(DATA + "ruleEachUse")
        @DisplayName("Section 6 - Each use")
        void eachUse(RuleCase c) throws Exception {
            assertEquals(c.doNotWater(), advisor.isDoNotWater(sensor(c)), c.id());
        }

        @Test
        @DisplayName("Each use - null data throws NullPointerException")
        void eachUseNull() {
            assertThrows(NullPointerException.class, () -> advisor.isDoNotWater(null));
        }

        @ParameterizedTest(name = "{0}")
        @MethodSource(DATA + "rulePairwiseDoNotWater")
        @DisplayName("Section 7 - Pairwise (one case per moisture-rain pair)")
        void pairwise(RuleCase c) throws Exception {
            assertEquals(c.doNotWater(), advisor.isDoNotWater(sensor(c)), c.id());
        }

        @Test
        @DisplayName("Pairwise - null data throws NullPointerException")
        void pairwiseNull() {
            assertThrows(NullPointerException.class, () -> advisor.isDoNotWater(null));
        }

        @ParameterizedTest(name = "moisture={0}, rain={1} -> {2}")
        @CsvSource({"39.99, true, true", "40, true, false"})
        @DisplayName("Section 8 - Decision coverage: D7 true and false")
        void decisionCoverage(double moisture, boolean rain, boolean expected) throws Exception {
            assertEquals(expected, advisor.isDoNotWater(sensor(moisture, 20, rain)));
        }
    }

    @Nested
    @DisplayName("U7 - isHeavyWatering")
    class HeavyWatering {

        @ParameterizedTest(name = "{0}")
        @MethodSource(DATA + "ruleEachUse")
        @DisplayName("Section 6 - Each use")
        void eachUse(RuleCase c) throws Exception {
            assertEquals(c.heavy(), advisor.isHeavyWatering(sensor(c)), c.id());
        }

        @Test
        @DisplayName("Each use - null data throws NullPointerException")
        void eachUseNull() {
            assertThrows(NullPointerException.class, () -> advisor.isHeavyWatering(null));
        }

        @ParameterizedTest(name = "{0}")
        @MethodSource(DATA + "rulePairwiseHeavy")
        @DisplayName("Section 7 - Pairwise")
        void pairwise(RuleCase c) throws Exception {
            assertEquals(c.heavy(), advisor.isHeavyWatering(sensor(c)), c.id());
        }

        @Test
        @DisplayName("Pairwise - null data throws NullPointerException")
        void pairwiseNull() {
            assertThrows(NullPointerException.class, () -> advisor.isHeavyWatering(null));
        }

        @ParameterizedTest(name = "moisture={0}, temperature={1} -> {2}")
        @CsvSource({"19.99, 25.01, true", "20, 25.01, false"})
        @DisplayName("Section 8 - Decision coverage: D9 true and false")
        void decisionCoverage(double moisture, double temperature, boolean expected) throws Exception {
            assertEquals(expected, advisor.isHeavyWatering(sensor(moisture, temperature, false)));
        }
    }

    @Nested
    @DisplayName("U8 - isLightWatering")
    class LightWatering {

        @ParameterizedTest(name = "{0}")
        @MethodSource(DATA + "ruleEachUse")
        @DisplayName("Section 6 - Each use")
        void eachUse(RuleCase c) throws Exception {
            assertEquals(c.light(), advisor.isLightWatering(sensor(c)), c.id());
        }

        @Test
        @DisplayName("Each use - null data throws NullPointerException")
        void eachUseNull() {
            assertThrows(NullPointerException.class, () -> advisor.isLightWatering(null));
        }

        @ParameterizedTest(name = "{0}")
        @MethodSource(DATA + "rulePairwiseLight")
        @DisplayName("Section 7 - Pairwise")
        void pairwise(RuleCase c) throws Exception {
            assertEquals(c.light(), advisor.isLightWatering(sensor(c)), c.id());
        }

        @Test
        @DisplayName("Pairwise - null data throws NullPointerException")
        void pairwiseNull() {
            assertThrows(NullPointerException.class, () -> advisor.isLightWatering(null));
        }

        @ParameterizedTest(name = "moisture={0}, temperature={1} -> {2}")
        @CsvSource({"20, 25.01, true", "40.01, 25.01, false"})
        @DisplayName("Section 8 - Decision coverage: D10 true and false")
        void decisionCoverage(double moisture, double temperature, boolean expected) throws Exception {
            assertEquals(expected, advisor.isLightWatering(sensor(moisture, temperature, false)));
        }
    }

    @Nested
    @DisplayName("U9 - isPeakHour")
    class PeakHour {

        @ParameterizedTest(name = "{0}")
        @MethodSource(DATA + "peakHour")
        @DisplayName("Section 6 - Each use")
        void eachUse(TimeCase c) {
            assertEquals(c.expected(), advisor.isPeakHour(c.time()), c.id());
        }

        @Test
        @DisplayName("Each use - null time throws NullPointerException")
        void eachUseNull() {
            assertThrows(NullPointerException.class, () -> advisor.isPeakHour(null));
        }

        @ParameterizedTest(name = "{0}")
        @MethodSource(DATA + "peakHour")
        @DisplayName("Section 7 - Pairwise (single variable: same set as each use)")
        void pairwise(TimeCase c) {
            assertEquals(c.expected(), advisor.isPeakHour(c.time()), c.id());
        }

        @Test
        @DisplayName("Pairwise - null time throws NullPointerException")
        void pairwiseNull() {
            assertThrows(NullPointerException.class, () -> advisor.isPeakHour(null));
        }

        @ParameterizedTest(name = "time={0} -> {1}")
        @CsvSource({"12:00, true", "16:00, false"})
        @DisplayName("Section 8 - Decision coverage: D8 time conditions true and false")
        void decisionCoverage(String time, boolean expected) {
            assertEquals(expected, advisor.isPeakHour(LocalTime.parse(time)));
        }
    }
}
