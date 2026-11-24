package es.uclm.esi.iso2.irrigation.domain;

import java.time.LocalTime;

public class SensorData {

    public static final double MIN_MOISTURE = 0.0;
    public static final double MAX_MOISTURE = 100.0;
    public static final double MIN_TEMPERATURE = -50.0;
    public static final double MAX_TEMPERATURE = 60.0;

    private final double soilMoisture;
    private final double temperature;
    private final boolean rainForecast;
    private final LocalTime time;

    public SensorData(double soilMoisture, double temperature,
                      boolean rainForecast, LocalTime time)
            throws InvalidSensorDataException {

        if (Double.isNaN(soilMoisture)
                || soilMoisture < MIN_MOISTURE || soilMoisture > MAX_MOISTURE) {
            throw new InvalidSensorDataException(
                    "Soil moisture must be between 0 and 100 %: " + soilMoisture);
        }
        if (Double.isNaN(temperature)
                || temperature < MIN_TEMPERATURE || temperature > MAX_TEMPERATURE) {
            throw new InvalidSensorDataException(
                    "Temperature must be between -50 and 60 C: " + temperature);
        }
        if (time == null) {
            throw new InvalidSensorDataException("Time cannot be null");
        }

        this.soilMoisture = soilMoisture;
        this.temperature = temperature;
        this.rainForecast = rainForecast;
        this.time = time;
    }

    public double getSoilMoisture() { return soilMoisture; }
    public double getTemperature()  { return temperature; }
    public boolean isRainForecast() { return rainForecast; }
    public LocalTime getTime()      { return time; }
}
