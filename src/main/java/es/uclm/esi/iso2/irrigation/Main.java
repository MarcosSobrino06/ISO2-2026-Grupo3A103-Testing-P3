package es.uclm.esi.iso2.irrigation;

import es.uclm.esi.iso2.irrigation.domain.InvalidSensorDataException;
import es.uclm.esi.iso2.irrigation.domain.IrrigationAdvisor;
import es.uclm.esi.iso2.irrigation.domain.SensorData;
import es.uclm.esi.iso2.irrigation.ui.ConsoleUI;

import java.time.LocalTime;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        ConsoleUI ui = new ConsoleUI(new Scanner(System.in), System.out);
        IrrigationAdvisor advisor = new IrrigationAdvisor();

        double moisture = ui.readDouble("Soil moisture (%): ");
        double temperature = ui.readDouble("Temperature (C): ");
        boolean rain = ui.readYesNo("Rain forecast in next 24h?");
        LocalTime time = ui.readTime("Current time");

        try {
            SensorData data = new SensorData(moisture, temperature, rain, time);
            ui.showRecommendation(advisor.recommend(data));
        } catch (InvalidSensorDataException e) {
            ui.showError(e.getMessage());
        }
    }
}
