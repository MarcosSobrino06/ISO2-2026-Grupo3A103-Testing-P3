package es.uclm.esi.iso2.irrigation.domain;

import java.time.LocalTime;

public class IrrigationAdvisor {

    public static final LocalTime PEAK_START = LocalTime.of(12, 0);
    public static final LocalTime PEAK_END   = LocalTime.of(16, 0);

    // Applies the rules in priority order (first match wins)
    public Recommendation recommend(SensorData data) {
        if (data == null) {
            throw new IllegalArgumentException("Sensor data cannot be null");
        }
        if (isCriticalWatering(data)) {
            return Recommendation.CRITICAL_WATERING;
        }
        if (isEmergencyDrainage(data)) {
            return Recommendation.EMERGENCY_DRAINAGE;
        }
        if (isDoNotWater(data)) {
            return Recommendation.DO_NOT_WATER;
        }

        Recommendation standard = standardWatering(data);
        if (standard != Recommendation.NO_ACTION && isPeakHour(data.getTime())) {
            return Recommendation.POSTPONE_WATERING;
        }
        return standard;
    }

    // R1: critical watering, always executed (even in peak hours)
    public boolean isCriticalWatering(SensorData d) {
        return d.getSoilMoisture() < 10;
    }

    // R2: root freezing risk
    public boolean isEmergencyDrainage(SensorData d) {
        return d.getSoilMoisture() > 60 && d.getTemperature() < 5;
    }

    // R3: dry soil but rain is coming
    public boolean isDoNotWater(SensorData d) {
        return d.getSoilMoisture() < 40 && d.isRainForecast();
    }

    // R4: heavy watering
    public boolean isHeavyWatering(SensorData d) {
        return d.getSoilMoisture() < 20 && d.getTemperature() > 25 && !d.isRainForecast();
    }

    // R5: light watering
    public boolean isLightWatering(SensorData d) {
        return d.getSoilMoisture() >= 20 && d.getSoilMoisture() <= 40
                && d.getTemperature() > 25 && !d.isRainForecast();
    }

    // R4 / R5: standard watering cycles
    public Recommendation standardWatering(SensorData d) {
        if (isHeavyWatering(d)) {
            return Recommendation.HEAVY_WATERING;
        }
        if (isLightWatering(d)) {
            return Recommendation.LIGHT_WATERING;
        }
        return Recommendation.NO_ACTION;
    }

    // R6: peak solar hours [12:00, 16:00) -> 12:00 included, 16:00 excluded
    public boolean isPeakHour(LocalTime time) {
        return !time.isBefore(PEAK_START) && time.isBefore(PEAK_END);
    }
}
