package es.uclm.iso2.irrigation.domain;

import java.time.LocalTime;

public class IrrigationAdvisor {

    public static final LocalTime PEAK_START = LocalTime.of(12, 0);
    public static final LocalTime PEAK_END   = LocalTime.of(16, 0);

    public Recommendation recommend(SensorData data) {
        if (data == null) {
            throw new IllegalArgumentException("Sensor data cannot be null");
        }

        double moisture = data.getSoilMoisture();
        double temp     = data.getTemperature();
        boolean rain    = data.isRainForecast();
        LocalTime time  = data.getTime();

        // R1: critical watering, always executed (even in peak hours)
        if (moisture < 10) {
            return Recommendation.CRITICAL_WATERING;
        }

        // R2: root freezing risk
        if (moisture > 60 && temp < 5) {
            return Recommendation.EMERGENCY_DRAINAGE;
        }

        // R3: dry soil but rain is coming
        if (moisture < 40 && rain) {
            return Recommendation.DO_NOT_WATER;
        }

        // R4 / R5: standard watering cycles
        Recommendation standard = Recommendation.NO_ACTION;
        if (moisture < 20 && temp > 25 && !rain) {
            standard = Recommendation.HEAVY_WATERING;
        } else if (moisture >= 20 && moisture <= 40 && temp > 25 && !rain) {
            standard = Recommendation.LIGHT_WATERING;
        }

        // R6: standard watering is postponed during peak solar hours
        if (standard != Recommendation.NO_ACTION && isPeakHour(time)) {
            return Recommendation.POSTPONE_WATERING;
        }

        return standard;
    }

    // Peak hours: [12:00, 16:00) -> 12:00 included, 16:00 excluded
    public boolean isPeakHour(LocalTime time) {
        return !time.isBefore(PEAK_START) && time.isBefore(PEAK_END);
    }
}
