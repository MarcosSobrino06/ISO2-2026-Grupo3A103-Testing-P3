package es.uclm.esi.iso2.irrigation.support;

import es.uclm.esi.iso2.irrigation.domain.Recommendation;

import java.time.LocalTime;
import java.util.List;
import java.util.stream.Stream;

import static es.uclm.esi.iso2.irrigation.domain.Recommendation.*;

/**
 * Test data transcribed from the Step 2 design document
 * (docs/ISO2-2026-Grupo3A103-Testing-P3.pdf).
 *
 * <p>Case identifiers (EU, PW, DC) match the tables of the design document:
 * section 6 (each use), section 7 (pairwise) and section 8 (decision
 * coverage). Every expected value was checked against the rules of the
 * statement before being written here.</p>
 */
public final class TestData {

    private TestData() {
    }

    /** Input of SensorData. */
    public record Input(String id, double moisture, double temperature, boolean rain, LocalTime time) {
        @Override
        public String toString() {
            return id;
        }
    }

    /** Input and expected result of IrrigationAdvisor.recommend. */
    public record RecommendCase(String id, double moisture, double temperature, boolean rain,
                                LocalTime time, Recommendation expected) {
        @Override
        public String toString() {
            return id;
        }
    }

    /** Input and expected result of standardWatering and of every rule method. */
    public record RuleCase(String id, double moisture, double temperature, boolean rain,
                           LocalTime time, Recommendation standard, boolean critical,
                           boolean drainage, boolean doNotWater, boolean heavy, boolean light) {
        @Override
        public String toString() {
            return id;
        }
    }

    /** Input and expected result of isPeakHour. */
    public record TimeCase(String id, LocalTime time, boolean expected) {
        @Override
        public String toString() {
            return id;
        }
    }

    private static Input input(String id, double moisture, double temperature, boolean rain, String time) {
        return new Input(id, moisture, temperature, rain, time == null ? null : LocalTime.parse(time));
    }

    private static RecommendCase recommendCase(String id, double moisture, double temperature,
                                               boolean rain, String time, Recommendation expected) {
        return new RecommendCase(id, moisture, temperature, rain, LocalTime.parse(time), expected);
    }

    private static RuleCase ruleCase(String id, double moisture, double temperature, boolean rain,
                                     String time, Recommendation standard, boolean critical,
                                     boolean drainage, boolean doNotWater, boolean heavy, boolean light) {
        return new RuleCase(id, moisture, temperature, rain, LocalTime.parse(time), standard,
                critical, drainage, doNotWater, heavy, light);
    }

    // ------------------------------------------------------------------
    // Section 6 - each use (EU cases)
    // ------------------------------------------------------------------

    public static final List<RecommendCase> RECOMMEND_EACH_USE = List.of(
            recommendCase("EU1", 0, -50, true, "00:00", CRITICAL_WATERING),
            recommendCase("EU2", 9.99, 25.01, false, "12:00", CRITICAL_WATERING),
            recommendCase("EU3", 10, 60, false, "11:59", HEAVY_WATERING),
            recommendCase("EU4", 19.99, 25.01, false, "15:59", POSTPONE_WATERING),
            recommendCase("EU5", 20, 25.01, false, "16:00", LIGHT_WATERING),
            recommendCase("EU6", 39.99, 5, true, "23:59", DO_NOT_WATER),
            recommendCase("EU7", 40, 60, false, "12:00", POSTPONE_WATERING),
            recommendCase("EU8", 40.01, 25, true, "00:00", NO_ACTION),
            recommendCase("EU9", 60, 4.99, false, "11:59", NO_ACTION),
            recommendCase("EU10", 60.01, 4.99, true, "15:59", EMERGENCY_DRAINAGE),
            recommendCase("EU11", 100, -50, false, "16:00", EMERGENCY_DRAINAGE)
    );

    public static final List<RuleCase> RULE_EACH_USE = List.of(
            ruleCase("EU1", 0, -50, true, "00:00", NO_ACTION,
                    true, false, true, false, false),
            ruleCase("EU2", 9.99, 25.01, false, "12:00", HEAVY_WATERING,
                    true, false, false, true, false),
            ruleCase("EU3", 10, 60, false, "11:59", HEAVY_WATERING,
                    false, false, false, true, false),
            ruleCase("EU4", 19.99, 25.01, false, "15:59", HEAVY_WATERING,
                    false, false, false, true, false),
            ruleCase("EU5", 20, 25.01, false, "16:00", LIGHT_WATERING,
                    false, false, false, false, true),
            ruleCase("EU6", 39.99, 5, true, "23:59", NO_ACTION,
                    false, false, true, false, false),
            ruleCase("EU7", 40, 60, false, "12:00", LIGHT_WATERING,
                    false, false, false, false, true),
            ruleCase("EU8", 40.01, 25, true, "00:00", NO_ACTION,
                    false, false, false, false, false),
            ruleCase("EU9", 60, 4.99, false, "11:59", NO_ACTION,
                    false, false, false, false, false),
            ruleCase("EU10", 60.01, 4.99, true, "15:59", NO_ACTION,
                    false, true, false, false, false),
            ruleCase("EU11", 100, -50, false, "16:00", NO_ACTION,
                    false, true, false, false, false)
    );

    /** Invalid SensorData inputs, one invalid value per case (section 6.2, EU13-EU23). */
    public static final List<Input> SENSOR_EACH_USE_INVALID = List.of(
            input("EU13", -0.01, 5, false, "12:00"),
            input("EU14", 100.01, 5, false, "12:00"),
            input("EU15", Double.NaN, 5, false, "12:00"),
            input("EU16", Double.POSITIVE_INFINITY, 5, false, "12:00"),
            input("EU17", Double.NEGATIVE_INFINITY, 5, false, "12:00"),
            input("EU18", 20, -50.01, false, "12:00"),
            input("EU19", 20, 60.01, false, "12:00"),
            input("EU20", 20, Double.NaN, false, "12:00"),
            input("EU21", 20, Double.POSITIVE_INFINITY, false, "12:00"),
            input("EU22", 20, Double.NEGATIVE_INFINITY, false, "12:00"),
            input("EU23", 20, 5, false, null)
    );

    // ------------------------------------------------------------------
    // Section 7 - pairwise (PW cases)
    // ------------------------------------------------------------------

    /** Valid pairwise set of recommend (section 7.2, PW1-PW66). */
    public static final List<RecommendCase> RECOMMEND_PAIRWISE = List.of(
            recommendCase("PW1", 0, -50, false, "23:59", CRITICAL_WATERING),
            recommendCase("PW2", 0, 4.99, false, "16:00", CRITICAL_WATERING),
            recommendCase("PW3", 0, 5, true, "11:59", CRITICAL_WATERING),
            recommendCase("PW4", 0, 25, true, "00:00", CRITICAL_WATERING),
            recommendCase("PW5", 0, 25.01, false, "12:00", CRITICAL_WATERING),
            recommendCase("PW6", 0, 60, true, "15:59", CRITICAL_WATERING),
            recommendCase("PW7", 9.99, -50, false, "00:00", CRITICAL_WATERING),
            recommendCase("PW8", 9.99, 4.99, false, "11:59", CRITICAL_WATERING),
            recommendCase("PW9", 9.99, 5, true, "15:59", CRITICAL_WATERING),
            recommendCase("PW10", 9.99, 25, false, "16:00", CRITICAL_WATERING),
            recommendCase("PW11", 9.99, 25.01, true, "23:59", CRITICAL_WATERING),
            recommendCase("PW12", 9.99, 60, false, "12:00", CRITICAL_WATERING),
            recommendCase("PW13", 10, -50, true, "12:00", DO_NOT_WATER),
            recommendCase("PW14", 10, 4.99, true, "00:00", DO_NOT_WATER),
            recommendCase("PW15", 10, 5, false, "16:00", NO_ACTION),
            recommendCase("PW16", 10, 25, false, "23:59", NO_ACTION),
            recommendCase("PW17", 10, 25.01, false, "15:59", POSTPONE_WATERING),
            recommendCase("PW18", 10, 60, false, "11:59", HEAVY_WATERING),
            recommendCase("PW19", 19.99, -50, true, "00:00", DO_NOT_WATER),
            recommendCase("PW20", 19.99, 4.99, false, "23:59", NO_ACTION),
            recommendCase("PW21", 19.99, 5, true, "15:59", DO_NOT_WATER),
            recommendCase("PW22", 19.99, 25, true, "11:59", DO_NOT_WATER),
            recommendCase("PW23", 19.99, 25.01, false, "16:00", HEAVY_WATERING),
            recommendCase("PW24", 19.99, 60, true, "12:00", DO_NOT_WATER),
            recommendCase("PW25", 20, -50, false, "15:59", NO_ACTION),
            recommendCase("PW26", 20, 4.99, false, "00:00", NO_ACTION),
            recommendCase("PW27", 20, 5, true, "23:59", DO_NOT_WATER),
            recommendCase("PW28", 20, 25, false, "11:59", NO_ACTION),
            recommendCase("PW29", 20, 25.01, true, "12:00", DO_NOT_WATER),
            recommendCase("PW30", 20, 60, false, "16:00", LIGHT_WATERING),
            recommendCase("PW31", 39.99, -50, true, "11:59", DO_NOT_WATER),
            recommendCase("PW32", 39.99, 4.99, true, "00:00", DO_NOT_WATER),
            recommendCase("PW33", 39.99, 5, false, "12:00", NO_ACTION),
            recommendCase("PW34", 39.99, 25, true, "15:59", DO_NOT_WATER),
            recommendCase("PW35", 39.99, 25.01, true, "16:00", DO_NOT_WATER),
            recommendCase("PW36", 39.99, 60, false, "23:59", LIGHT_WATERING),
            recommendCase("PW37", 40, -50, false, "15:59", NO_ACTION),
            recommendCase("PW38", 40, 4.99, false, "23:59", NO_ACTION),
            recommendCase("PW39", 40, 5, false, "11:59", NO_ACTION),
            recommendCase("PW40", 40, 25, true, "16:00", NO_ACTION),
            recommendCase("PW41", 40, 25.01, true, "12:00", NO_ACTION),
            recommendCase("PW42", 40, 60, false, "00:00", LIGHT_WATERING),
            recommendCase("PW43", 40.01, -50, true, "23:59", NO_ACTION),
            recommendCase("PW44", 40.01, 4.99, false, "12:00", NO_ACTION),
            recommendCase("PW45", 40.01, 5, false, "00:00", NO_ACTION),
            recommendCase("PW46", 40.01, 25, true, "15:59", NO_ACTION),
            recommendCase("PW47", 40.01, 25.01, true, "11:59", NO_ACTION),
            recommendCase("PW48", 40.01, 60, true, "16:00", NO_ACTION),
            recommendCase("PW49", 60, -50, false, "23:59", NO_ACTION),
            recommendCase("PW50", 60, 4.99, true, "15:59", NO_ACTION),
            recommendCase("PW51", 60, 5, false, "00:00", NO_ACTION),
            recommendCase("PW52", 60, 25, false, "12:00", NO_ACTION),
            recommendCase("PW53", 60, 25.01, false, "16:00", NO_ACTION),
            recommendCase("PW54", 60, 60, true, "11:59", NO_ACTION),
            recommendCase("PW55", 60.01, -50, false, "16:00", EMERGENCY_DRAINAGE),
            recommendCase("PW56", 60.01, 4.99, true, "11:59", EMERGENCY_DRAINAGE),
            recommendCase("PW57", 60.01, 5, true, "15:59", NO_ACTION),
            recommendCase("PW58", 60.01, 25, false, "23:59", NO_ACTION),
            recommendCase("PW59", 60.01, 25.01, false, "00:00", NO_ACTION),
            recommendCase("PW60", 60.01, 60, true, "12:00", NO_ACTION),
            recommendCase("PW61", 100, -50, true, "11:59", EMERGENCY_DRAINAGE),
            recommendCase("PW62", 100, 4.99, false, "16:00", EMERGENCY_DRAINAGE),
            recommendCase("PW63", 100, 5, false, "00:00", NO_ACTION),
            recommendCase("PW64", 100, 25, false, "23:59", NO_ACTION),
            recommendCase("PW65", 100, 25.01, true, "15:59", NO_ACTION),
            recommendCase("PW66", 100, 60, true, "12:00", NO_ACTION)
    );

    /** Expected results of every rule method for the valid pairwise set (section 7.4). */
    public static final List<RuleCase> RULE_PAIRWISE = List.of(
            ruleCase("PW1", 0, -50, false, "23:59", NO_ACTION,
                    true, false, false, false, false),
            ruleCase("PW2", 0, 4.99, false, "16:00", NO_ACTION,
                    true, false, false, false, false),
            ruleCase("PW3", 0, 5, true, "11:59", NO_ACTION,
                    true, false, true, false, false),
            ruleCase("PW4", 0, 25, true, "00:00", NO_ACTION,
                    true, false, true, false, false),
            ruleCase("PW5", 0, 25.01, false, "12:00", HEAVY_WATERING,
                    true, false, false, true, false),
            ruleCase("PW6", 0, 60, true, "15:59", NO_ACTION,
                    true, false, true, false, false),
            ruleCase("PW7", 9.99, -50, false, "00:00", NO_ACTION,
                    true, false, false, false, false),
            ruleCase("PW8", 9.99, 4.99, false, "11:59", NO_ACTION,
                    true, false, false, false, false),
            ruleCase("PW9", 9.99, 5, true, "15:59", NO_ACTION,
                    true, false, true, false, false),
            ruleCase("PW10", 9.99, 25, false, "16:00", NO_ACTION,
                    true, false, false, false, false),
            ruleCase("PW11", 9.99, 25.01, true, "23:59", NO_ACTION,
                    true, false, true, false, false),
            ruleCase("PW12", 9.99, 60, false, "12:00", HEAVY_WATERING,
                    true, false, false, true, false),
            ruleCase("PW13", 10, -50, true, "12:00", NO_ACTION,
                    false, false, true, false, false),
            ruleCase("PW14", 10, 4.99, true, "00:00", NO_ACTION,
                    false, false, true, false, false),
            ruleCase("PW15", 10, 5, false, "16:00", NO_ACTION,
                    false, false, false, false, false),
            ruleCase("PW16", 10, 25, false, "23:59", NO_ACTION,
                    false, false, false, false, false),
            ruleCase("PW17", 10, 25.01, false, "15:59", HEAVY_WATERING,
                    false, false, false, true, false),
            ruleCase("PW18", 10, 60, false, "11:59", HEAVY_WATERING,
                    false, false, false, true, false),
            ruleCase("PW19", 19.99, -50, true, "00:00", NO_ACTION,
                    false, false, true, false, false),
            ruleCase("PW20", 19.99, 4.99, false, "23:59", NO_ACTION,
                    false, false, false, false, false),
            ruleCase("PW21", 19.99, 5, true, "15:59", NO_ACTION,
                    false, false, true, false, false),
            ruleCase("PW22", 19.99, 25, true, "11:59", NO_ACTION,
                    false, false, true, false, false),
            ruleCase("PW23", 19.99, 25.01, false, "16:00", HEAVY_WATERING,
                    false, false, false, true, false),
            ruleCase("PW24", 19.99, 60, true, "12:00", NO_ACTION,
                    false, false, true, false, false),
            ruleCase("PW25", 20, -50, false, "15:59", NO_ACTION,
                    false, false, false, false, false),
            ruleCase("PW26", 20, 4.99, false, "00:00", NO_ACTION,
                    false, false, false, false, false),
            ruleCase("PW27", 20, 5, true, "23:59", NO_ACTION,
                    false, false, true, false, false),
            ruleCase("PW28", 20, 25, false, "11:59", NO_ACTION,
                    false, false, false, false, false),
            ruleCase("PW29", 20, 25.01, true, "12:00", NO_ACTION,
                    false, false, true, false, false),
            ruleCase("PW30", 20, 60, false, "16:00", LIGHT_WATERING,
                    false, false, false, false, true),
            ruleCase("PW31", 39.99, -50, true, "11:59", NO_ACTION,
                    false, false, true, false, false),
            ruleCase("PW32", 39.99, 4.99, true, "00:00", NO_ACTION,
                    false, false, true, false, false),
            ruleCase("PW33", 39.99, 5, false, "12:00", NO_ACTION,
                    false, false, false, false, false),
            ruleCase("PW34", 39.99, 25, true, "15:59", NO_ACTION,
                    false, false, true, false, false),
            ruleCase("PW35", 39.99, 25.01, true, "16:00", NO_ACTION,
                    false, false, true, false, false),
            ruleCase("PW36", 39.99, 60, false, "23:59", LIGHT_WATERING,
                    false, false, false, false, true),
            ruleCase("PW37", 40, -50, false, "15:59", NO_ACTION,
                    false, false, false, false, false),
            ruleCase("PW38", 40, 4.99, false, "23:59", NO_ACTION,
                    false, false, false, false, false),
            ruleCase("PW39", 40, 5, false, "11:59", NO_ACTION,
                    false, false, false, false, false),
            ruleCase("PW40", 40, 25, true, "16:00", NO_ACTION,
                    false, false, false, false, false),
            ruleCase("PW41", 40, 25.01, true, "12:00", NO_ACTION,
                    false, false, false, false, false),
            ruleCase("PW42", 40, 60, false, "00:00", LIGHT_WATERING,
                    false, false, false, false, true),
            ruleCase("PW43", 40.01, -50, true, "23:59", NO_ACTION,
                    false, false, false, false, false),
            ruleCase("PW44", 40.01, 4.99, false, "12:00", NO_ACTION,
                    false, false, false, false, false),
            ruleCase("PW45", 40.01, 5, false, "00:00", NO_ACTION,
                    false, false, false, false, false),
            ruleCase("PW46", 40.01, 25, true, "15:59", NO_ACTION,
                    false, false, false, false, false),
            ruleCase("PW47", 40.01, 25.01, true, "11:59", NO_ACTION,
                    false, false, false, false, false),
            ruleCase("PW48", 40.01, 60, true, "16:00", NO_ACTION,
                    false, false, false, false, false),
            ruleCase("PW49", 60, -50, false, "23:59", NO_ACTION,
                    false, false, false, false, false),
            ruleCase("PW50", 60, 4.99, true, "15:59", NO_ACTION,
                    false, false, false, false, false),
            ruleCase("PW51", 60, 5, false, "00:00", NO_ACTION,
                    false, false, false, false, false),
            ruleCase("PW52", 60, 25, false, "12:00", NO_ACTION,
                    false, false, false, false, false),
            ruleCase("PW53", 60, 25.01, false, "16:00", NO_ACTION,
                    false, false, false, false, false),
            ruleCase("PW54", 60, 60, true, "11:59", NO_ACTION,
                    false, false, false, false, false),
            ruleCase("PW55", 60.01, -50, false, "16:00", NO_ACTION,
                    false, true, false, false, false),
            ruleCase("PW56", 60.01, 4.99, true, "11:59", NO_ACTION,
                    false, true, false, false, false),
            ruleCase("PW57", 60.01, 5, true, "15:59", NO_ACTION,
                    false, false, false, false, false),
            ruleCase("PW58", 60.01, 25, false, "23:59", NO_ACTION,
                    false, false, false, false, false),
            ruleCase("PW59", 60.01, 25.01, false, "00:00", NO_ACTION,
                    false, false, false, false, false),
            ruleCase("PW60", 60.01, 60, true, "12:00", NO_ACTION,
                    false, false, false, false, false),
            ruleCase("PW61", 100, -50, true, "11:59", NO_ACTION,
                    false, true, false, false, false),
            ruleCase("PW62", 100, 4.99, false, "16:00", NO_ACTION,
                    false, true, false, false, false),
            ruleCase("PW63", 100, 5, false, "00:00", NO_ACTION,
                    false, false, false, false, false),
            ruleCase("PW64", 100, 25, false, "23:59", NO_ACTION,
                    false, false, false, false, false),
            ruleCase("PW65", 100, 25.01, true, "15:59", NO_ACTION,
                    false, false, false, false, false),
            ruleCase("PW66", 100, 60, true, "12:00", NO_ACTION,
                    false, false, false, false, false)
    );

    /** One case per moisture-rain pair, for U6 (section 7.4: 22 cases). */
    public static final List<RuleCase> RULE_PAIRWISE_DO_NOT_WATER = List.of(
            ruleCase("PW1", 0, -50, false, "23:59", NO_ACTION,
                    true, false, false, false, false),
            ruleCase("PW3", 0, 5, true, "11:59", NO_ACTION,
                    true, false, true, false, false),
            ruleCase("PW7", 9.99, -50, false, "00:00", NO_ACTION,
                    true, false, false, false, false),
            ruleCase("PW9", 9.99, 5, true, "15:59", NO_ACTION,
                    true, false, true, false, false),
            ruleCase("PW13", 10, -50, true, "12:00", NO_ACTION,
                    false, false, true, false, false),
            ruleCase("PW15", 10, 5, false, "16:00", NO_ACTION,
                    false, false, false, false, false),
            ruleCase("PW19", 19.99, -50, true, "00:00", NO_ACTION,
                    false, false, true, false, false),
            ruleCase("PW20", 19.99, 4.99, false, "23:59", NO_ACTION,
                    false, false, false, false, false),
            ruleCase("PW25", 20, -50, false, "15:59", NO_ACTION,
                    false, false, false, false, false),
            ruleCase("PW27", 20, 5, true, "23:59", NO_ACTION,
                    false, false, true, false, false),
            ruleCase("PW31", 39.99, -50, true, "11:59", NO_ACTION,
                    false, false, true, false, false),
            ruleCase("PW33", 39.99, 5, false, "12:00", NO_ACTION,
                    false, false, false, false, false),
            ruleCase("PW37", 40, -50, false, "15:59", NO_ACTION,
                    false, false, false, false, false),
            ruleCase("PW40", 40, 25, true, "16:00", NO_ACTION,
                    false, false, false, false, false),
            ruleCase("PW43", 40.01, -50, true, "23:59", NO_ACTION,
                    false, false, false, false, false),
            ruleCase("PW44", 40.01, 4.99, false, "12:00", NO_ACTION,
                    false, false, false, false, false),
            ruleCase("PW49", 60, -50, false, "23:59", NO_ACTION,
                    false, false, false, false, false),
            ruleCase("PW50", 60, 4.99, true, "15:59", NO_ACTION,
                    false, false, false, false, false),
            ruleCase("PW55", 60.01, -50, false, "16:00", NO_ACTION,
                    false, true, false, false, false),
            ruleCase("PW56", 60.01, 4.99, true, "11:59", NO_ACTION,
                    false, true, false, false, false),
            ruleCase("PW61", 100, -50, true, "11:59", NO_ACTION,
                    false, true, false, false, false),
            ruleCase("PW62", 100, 4.99, false, "16:00", NO_ACTION,
                    false, true, false, false, false)
    );

    /** Invalid SensorData inputs for pairwise coverage (section 7.3, 96 cases). */
    public static final List<Input> SENSOR_PAIRWISE_INVALID = List.of(
            input("PW-M-01", -0.01, -50, true, "00:00"),
            input("PW-M-02", -0.01, 4.99, false, "11:59"),
            input("PW-M-03", -0.01, 5, true, "12:00"),
            input("PW-M-04", -0.01, 25, false, "15:59"),
            input("PW-M-05", -0.01, 25.01, true, "16:00"),
            input("PW-M-06", -0.01, 60, false, "23:59"),
            input("PW-M-07", 100.01, -50, false, "11:59"),
            input("PW-M-08", 100.01, 4.99, true, "12:00"),
            input("PW-M-09", 100.01, 5, false, "15:59"),
            input("PW-M-10", 100.01, 25, true, "16:00"),
            input("PW-M-11", 100.01, 25.01, false, "23:59"),
            input("PW-M-12", 100.01, 60, true, "00:00"),
            input("PW-M-13", Double.NaN, -50, true, "12:00"),
            input("PW-M-14", Double.NaN, 4.99, false, "15:59"),
            input("PW-M-15", Double.NaN, 5, true, "16:00"),
            input("PW-M-16", Double.NaN, 25, false, "23:59"),
            input("PW-M-17", Double.NaN, 25.01, true, "00:00"),
            input("PW-M-18", Double.NaN, 60, false, "11:59"),
            input("PW-M-19", Double.POSITIVE_INFINITY, -50, false, "15:59"),
            input("PW-M-20", Double.POSITIVE_INFINITY, 4.99, true, "16:00"),
            input("PW-M-21", Double.POSITIVE_INFINITY, 5, false, "23:59"),
            input("PW-M-22", Double.POSITIVE_INFINITY, 25, true, "00:00"),
            input("PW-M-23", Double.POSITIVE_INFINITY, 25.01, false, "11:59"),
            input("PW-M-24", Double.POSITIVE_INFINITY, 60, true, "12:00"),
            input("PW-M-25", Double.NEGATIVE_INFINITY, -50, true, "16:00"),
            input("PW-M-26", Double.NEGATIVE_INFINITY, 4.99, false, "23:59"),
            input("PW-M-27", Double.NEGATIVE_INFINITY, 5, true, "00:00"),
            input("PW-M-28", Double.NEGATIVE_INFINITY, 25, false, "11:59"),
            input("PW-M-29", Double.NEGATIVE_INFINITY, 25.01, true, "12:00"),
            input("PW-M-30", Double.NEGATIVE_INFINITY, 60, false, "15:59"),
            input("PW-T-01", 0, -50.01, true, "00:00"),
            input("PW-T-02", 0, 60.01, false, "11:59"),
            input("PW-T-03", 0, Double.NaN, true, "12:00"),
            input("PW-T-04", 0, Double.POSITIVE_INFINITY, false, "15:59"),
            input("PW-T-05", 0, Double.NEGATIVE_INFINITY, true, "16:00"),
            input("PW-T-06", 9.99, -50.01, false, "11:59"),
            input("PW-T-07", 9.99, 60.01, true, "12:00"),
            input("PW-T-08", 9.99, Double.NaN, false, "15:59"),
            input("PW-T-09", 9.99, Double.POSITIVE_INFINITY, true, "16:00"),
            input("PW-T-10", 9.99, Double.NEGATIVE_INFINITY, false, "23:59"),
            input("PW-T-11", 10, -50.01, true, "12:00"),
            input("PW-T-12", 10, 60.01, false, "15:59"),
            input("PW-T-13", 10, Double.NaN, true, "16:00"),
            input("PW-T-14", 10, Double.POSITIVE_INFINITY, false, "23:59"),
            input("PW-T-15", 10, Double.NEGATIVE_INFINITY, true, "00:00"),
            input("PW-T-16", 19.99, -50.01, false, "15:59"),
            input("PW-T-17", 19.99, 60.01, true, "16:00"),
            input("PW-T-18", 19.99, Double.NaN, false, "23:59"),
            input("PW-T-19", 19.99, Double.POSITIVE_INFINITY, true, "00:00"),
            input("PW-T-20", 19.99, Double.NEGATIVE_INFINITY, false, "11:59"),
            input("PW-T-21", 20, -50.01, true, "16:00"),
            input("PW-T-22", 20, 60.01, false, "23:59"),
            input("PW-T-23", 20, Double.NaN, true, "00:00"),
            input("PW-T-24", 20, Double.POSITIVE_INFINITY, false, "11:59"),
            input("PW-T-25", 20, Double.NEGATIVE_INFINITY, true, "12:00"),
            input("PW-T-26", 39.99, -50.01, false, "23:59"),
            input("PW-T-27", 39.99, 60.01, true, "00:00"),
            input("PW-T-28", 39.99, Double.NaN, false, "11:59"),
            input("PW-T-29", 39.99, Double.POSITIVE_INFINITY, true, "12:00"),
            input("PW-T-30", 39.99, Double.NEGATIVE_INFINITY, false, "15:59"),
            input("PW-T-31", 40, -50.01, true, "00:00"),
            input("PW-T-32", 40, 60.01, false, "11:59"),
            input("PW-T-33", 40, Double.NaN, true, "12:00"),
            input("PW-T-34", 40, Double.POSITIVE_INFINITY, false, "15:59"),
            input("PW-T-35", 40, Double.NEGATIVE_INFINITY, true, "16:00"),
            input("PW-T-36", 40.01, -50.01, false, "11:59"),
            input("PW-T-37", 40.01, 60.01, true, "12:00"),
            input("PW-T-38", 40.01, Double.NaN, false, "15:59"),
            input("PW-T-39", 40.01, Double.POSITIVE_INFINITY, true, "16:00"),
            input("PW-T-40", 40.01, Double.NEGATIVE_INFINITY, false, "23:59"),
            input("PW-T-41", 60, -50.01, true, "12:00"),
            input("PW-T-42", 60, 60.01, false, "15:59"),
            input("PW-T-43", 60, Double.NaN, true, "16:00"),
            input("PW-T-44", 60, Double.POSITIVE_INFINITY, false, "23:59"),
            input("PW-T-45", 60, Double.NEGATIVE_INFINITY, true, "00:00"),
            input("PW-T-46", 60.01, -50.01, false, "15:59"),
            input("PW-T-47", 60.01, 60.01, true, "16:00"),
            input("PW-T-48", 60.01, Double.NaN, false, "23:59"),
            input("PW-T-49", 60.01, Double.POSITIVE_INFINITY, true, "00:00"),
            input("PW-T-50", 60.01, Double.NEGATIVE_INFINITY, false, "11:59"),
            input("PW-T-51", 100, -50.01, true, "16:00"),
            input("PW-T-52", 100, 60.01, false, "23:59"),
            input("PW-T-53", 100, Double.NaN, true, "00:00"),
            input("PW-T-54", 100, Double.POSITIVE_INFINITY, false, "11:59"),
            input("PW-T-55", 100, Double.NEGATIVE_INFINITY, true, "12:00"),
            input("PW-H-01", 0, -50, true, null),
            input("PW-H-02", 9.99, 4.99, false, null),
            input("PW-H-03", 10, 5, true, null),
            input("PW-H-04", 19.99, 25, false, null),
            input("PW-H-05", 20, 25.01, true, null),
            input("PW-H-06", 39.99, 60, false, null),
            input("PW-H-07", 40, -50, false, null),
            input("PW-H-08", 40.01, 4.99, true, null),
            input("PW-H-09", 60, 5, false, null),
            input("PW-H-10", 60.01, 25, true, null),
            input("PW-H-11", 100, 25.01, false, null)
    );

    // ------------------------------------------------------------------
    // Section 8 - decision coverage (DC cases)
    // ------------------------------------------------------------------

    public static final List<Input> SENSOR_DECISION = List.of(
            input("DC1", 20, 5, false, "12:00"),
            input("DC2", -0.01, 5, false, "12:00"),
            input("DC3", 20, -50.01, false, "12:00"),
            input("DC4", 20, 5, false, null)
    );

    public static final List<RecommendCase> RECOMMEND_DECISION = List.of(
            recommendCase("DC6", 9.99, 25.01, false, "12:00", CRITICAL_WATERING),
            recommendCase("DC7", 60.01, 4.99, false, "12:00", EMERGENCY_DRAINAGE),
            recommendCase("DC8", 39.99, 25.01, true, "12:00", DO_NOT_WATER),
            recommendCase("DC9", 19.99, 25.01, false, "12:00", POSTPONE_WATERING),
            recommendCase("DC10", 20, 25.01, false, "16:00", LIGHT_WATERING),
            recommendCase("DC11", 40.01, 25.01, false, "12:00", NO_ACTION)
    );

    // ------------------------------------------------------------------
    // U9 isPeakHour (section 6.4 / 7.5)
    // ------------------------------------------------------------------

    public static final List<TimeCase> PEAK_HOUR = List.of(
            new TimeCase("U9-01 00:00", LocalTime.parse("00:00"), false),
            new TimeCase("U9-02 11:59", LocalTime.parse("11:59"), false),
            new TimeCase("U9-03 11:59:59.999999999", LocalTime.parse("11:59:59.999999999"), false),
            new TimeCase("U9-04 12:00", LocalTime.parse("12:00"), true),
            new TimeCase("U9-05 15:59", LocalTime.parse("15:59"), true),
            new TimeCase("U9-06 15:59:59.999999999", LocalTime.parse("15:59:59.999999999"), true),
            new TimeCase("U9-07 16:00", LocalTime.parse("16:00"), false),
            new TimeCase("U9-08 23:59", LocalTime.parse("23:59"), false)
    );

    // ------------------------------------------------------------------
    // Views used by the parameterized tests
    // ------------------------------------------------------------------

    public static Stream<RecommendCase> recommendEachUse() {
        return RECOMMEND_EACH_USE.stream();
    }

    public static Stream<RecommendCase> recommendPairwise() {
        return RECOMMEND_PAIRWISE.stream();
    }

    public static Stream<RecommendCase> recommendDecision() {
        return RECOMMEND_DECISION.stream();
    }

    public static Stream<Input> sensorEachUseValid() {
        return RECOMMEND_EACH_USE.stream().map(TestData::toInput);
    }

    public static Stream<Input> sensorEachUseInvalid() {
        return SENSOR_EACH_USE_INVALID.stream();
    }

    public static Stream<Input> sensorPairwiseValid() {
        return RECOMMEND_PAIRWISE.stream().map(TestData::toInput);
    }

    public static Stream<Input> sensorPairwiseInvalid() {
        return SENSOR_PAIRWISE_INVALID.stream();
    }

    public static Stream<Input> sensorDecision() {
        return SENSOR_DECISION.stream();
    }

    public static Stream<TimeCase> peakHour() {
        return PEAK_HOUR.stream();
    }

    public static Stream<RuleCase> ruleEachUse() {
        return RULE_EACH_USE.stream();
    }

    public static Stream<RuleCase> rulePairwiseStandard() {
        return RULE_PAIRWISE.stream();
    }

    public static Stream<RuleCase> rulePairwiseDrainage() {
        return RULE_PAIRWISE.stream();
    }

    public static Stream<RuleCase> rulePairwiseDoNotWater() {
        return RULE_PAIRWISE_DO_NOT_WATER.stream();
    }

    public static Stream<RuleCase> rulePairwiseHeavy() {
        return RULE_PAIRWISE.stream();
    }

    public static Stream<RuleCase> rulePairwiseLight() {
        return RULE_PAIRWISE.stream();
    }

    public static Input toInput(RecommendCase c) {
        return new Input(c.id(), c.moisture(), c.temperature(), c.rain(), c.time());
    }
}
