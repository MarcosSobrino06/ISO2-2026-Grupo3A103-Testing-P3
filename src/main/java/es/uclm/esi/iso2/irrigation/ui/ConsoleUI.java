package es.uclm.esi.iso2.irrigation.ui;

import es.uclm.esi.iso2.irrigation.domain.Recommendation;

import java.io.PrintStream;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class ConsoleUI {

    private final Scanner in;
    private final PrintStream out;

    public ConsoleUI(Scanner in, PrintStream out) {
        this.in = in;
        this.out = out;
    }

    public double readDouble(String prompt) {
        while (true) {
            out.print(prompt);
            String line = in.nextLine().trim().replace(',', '.');
            try {
                return Double.parseDouble(line);
            } catch (NumberFormatException e) {
                out.println("  Invalid number, try again.");
            }
        }
    }

    public boolean readYesNo(String prompt) {
        while (true) {
            out.print(prompt + " (y/n): ");
            String line = in.nextLine().trim().toLowerCase();
            if (line.equals("y") || line.equals("s")) {
                return true;
            }
            if (line.equals("n")) {
                return false;
            }
            out.println("  Please answer y or n.");
        }
    }

    public LocalTime readTime(String prompt) {
        while (true) {
            out.print(prompt + " (HH:mm): ");
            String line = in.nextLine().trim();
            try {
                return LocalTime.parse(line);
            } catch (DateTimeParseException e) {
                out.println("  Invalid time format, use HH:mm (e.g. 13:45).");
            }
        }
    }

    public void showRecommendation(Recommendation r) {
        out.println("Recommendation: " + r.getLabel());
    }

    public void showError(String message) {
        out.println("Error: " + message);
    }
}
