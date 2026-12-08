package es.uclm.esi.iso2.irrigation.ui;

import es.uclm.esi.iso2.irrigation.domain.Recommendation;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalTime;
import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Units U10-U14: {@link ConsoleUI}.
 *
 * <p>Implements the test cases of sections 6 and 8 of the Step 2 document. Each
 * unit has a single variable, so the pairwise set of section 7.5 is the same
 * set as section 6 and is not duplicated here. No keyboard or screen is used:
 * the tests inject a {@link java.util.Scanner} and a {@link PrintStream}.</p>
 */
@DisplayName("U10-U14 - ConsoleUI")
class ConsoleUITest {

    private final ByteArrayOutputStream output = new ByteArrayOutputStream();

    private ConsoleUI ui(String input) {
        return new ConsoleUI(new Scanner(input),
                new PrintStream(output, true, StandardCharsets.UTF_8));
    }

    private String output() {
        return output.toString(StandardCharsets.UTF_8);
    }

    @Nested
    @DisplayName("Section 6 - Each use: U10 readDouble")
    class ReadDouble {

        static Stream<Arguments> validValues() {
            return Stream.of(
                    Arguments.of("15.5", 15.5),
                    Arguments.of("-3", -3.0),
                    Arguments.of("15,5", 15.5),
                    Arguments.of(" 15 ", 15.0));
        }

        @ParameterizedTest(name = "line \"{0}\" -> {1}")
        @MethodSource("validValues")
        @DisplayName("Parses a valid number")
        void parsesValidNumber(String line, double expected) {
            assertEquals(expected, ui(line + "\n").readDouble("Value: "));
        }

        @Test
        @DisplayName("Accepts NaN (it is rejected later by U1)")
        void acceptsNaN() {
            assertTrue(Double.isNaN(ui("NaN\n").readDouble("Value: ")));
        }

        static Stream<Arguments> invalidValues() {
            return Stream.of(
                    Arguments.of("abc", "abc\n12.5\n"),
                    Arguments.of("empty text", "\n12.5\n"),
                    Arguments.of("1.234,5", "1.234,5\n12.5\n"));
        }

        @ParameterizedTest(name = "{0}")
        @MethodSource("invalidValues")
        @DisplayName("Shows an error and retries")
        void showsErrorAndRetries(String label, String input) {
            assertEquals(12.5, ui(input).readDouble("Value: "));
            assertTrue(output().contains("Invalid number, try again."));
        }

        @Test
        @DisplayName("End of input throws NoSuchElementException")
        void endOfInput() {
            assertThrows(NoSuchElementException.class, () -> ui("").readDouble("Value: "));
        }
    }

    @Nested
    @DisplayName("Section 6 - Each use: U11 readYesNo")
    class ReadYesNo {

        static Stream<Arguments> values() {
            return Stream.of(
                    Arguments.of("y", true),
                    Arguments.of("s", true),
                    Arguments.of("n", false),
                    Arguments.of("Y", true),
                    Arguments.of(" n ", false));
        }

        @ParameterizedTest(name = "line \"{0}\" -> {1}")
        @MethodSource("values")
        @DisplayName("Parses a valid answer")
        void parsesValidAnswer(String line, boolean expected) {
            assertEquals(expected, ui(line + "\n").readYesNo("Rain?"));
        }

        static Stream<Arguments> invalidValues() {
            return Stream.of(
                    Arguments.of("yes", "yes\nn\n"),
                    Arguments.of("empty text", "\nn\n"));
        }

        @ParameterizedTest(name = "{0}")
        @MethodSource("invalidValues")
        @DisplayName("Shows an error and retries")
        void showsErrorAndRetries(String label, String input) {
            assertFalse(ui(input).readYesNo("Rain?"));
            assertTrue(output().contains("Please answer y or n."));
        }

        @Test
        @DisplayName("End of input throws NoSuchElementException")
        void endOfInput() {
            assertThrows(NoSuchElementException.class, () -> ui("").readYesNo("Rain?"));
        }
    }

    @Nested
    @DisplayName("Section 6 - Each use: U12 readTime")
    class ReadTime {

        static Stream<Arguments> validValues() {
            return Stream.of(
                    Arguments.of("13:45", LocalTime.parse("13:45")),
                    Arguments.of("00:00", LocalTime.parse("00:00")),
                    Arguments.of("23:59", LocalTime.parse("23:59")),
                    Arguments.of("13:45:30", LocalTime.parse("13:45:30")));
        }

        @ParameterizedTest(name = "line \"{0}\" -> {1}")
        @MethodSource("validValues")
        @DisplayName("Parses a valid time")
        void parsesValidTime(String line, LocalTime expected) {
            assertEquals(expected, ui(line + "\n").readTime("Time: "));
        }

        static Stream<Arguments> invalidValues() {
            return Stream.of(
                    Arguments.of("24:00", "24:00\n13:45\n"),
                    Arguments.of("12:60", "12:60\n13:45\n"),
                    Arguments.of("9:30", "9:30\n13:45\n"),
                    Arguments.of("abc", "abc\n13:45\n"),
                    Arguments.of("empty text", "\n13:45\n"));
        }

        @ParameterizedTest(name = "{0}")
        @MethodSource("invalidValues")
        @DisplayName("Shows an error and retries")
        void showsErrorAndRetries(String label, String input) {
            assertEquals(LocalTime.parse("13:45"), ui(input).readTime("Time: "));
            assertTrue(output().contains("Invalid time format, use HH:mm (e.g. 13:45)."));
        }

        @Test
        @DisplayName("End of input throws NoSuchElementException")
        void endOfInput() {
            assertThrows(NoSuchElementException.class, () -> ui("").readTime("Time: "));
        }
    }

    @Nested
    @DisplayName("Section 6 - Each use: U13 showRecommendation")
    class ShowRecommendation {

        @ParameterizedTest(name = "{0}")
        @EnumSource(Recommendation.class)
        @DisplayName("Prints the label of the recommendation")
        void printsLabel(Recommendation recommendation) {
            ui("").showRecommendation(recommendation);
            assertEquals("Recommendation: " + recommendation.getLabel() + System.lineSeparator(), output());
        }

        @Test
        @DisplayName("Null recommendation throws NullPointerException")
        void nullRecommendation() {
            assertThrows(NullPointerException.class, () -> ui("").showRecommendation(null));
        }
    }

    @Nested
    @DisplayName("Section 6 - Each use: U14 showError")
    class ShowError {

        static Stream<Arguments> messages() {
            return Stream.of(
                    Arguments.of("text", "Error: text"),
                    Arguments.of("", "Error: "),
                    Arguments.of(null, "Error: null"));
        }

        @ParameterizedTest(name = "message \"{0}\" -> \"{1}\"")
        @MethodSource("messages")
        @DisplayName("Prints the error message")
        void printsMessage(String message, String expected) {
            ui("").showError(message);
            assertEquals(expected + System.lineSeparator(), output());
        }
    }

    @Nested
    @DisplayName("Section 8 - Decision coverage: U11 D11 and D12")
    class ReadYesNoDecisionCoverage {

        @Test
        @DisplayName("y -> true (D11 true)")
        void yIsTrue() {
            assertTrue(ui("y\n").readYesNo("Rain?"));
        }

        @Test
        @DisplayName("n -> false (D11 false, D12 true)")
        void nIsFalse() {
            assertFalse(ui("n\n").readYesNo("Rain?"));
        }

        @Test
        @DisplayName("yes, then n -> error text and false (D11 false, D12 false)")
        void yesThenN() {
            assertFalse(ui("yes\nn\n").readYesNo("Rain?"));
            assertTrue(output().contains("Please answer y or n."));
        }
    }
}
