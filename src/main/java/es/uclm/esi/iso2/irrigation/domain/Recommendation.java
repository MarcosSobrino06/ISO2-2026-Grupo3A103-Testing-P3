package es.uclm.esi.iso2.irrigation.domain;

public enum Recommendation {
    CRITICAL_WATERING("Critical Watering"),
    EMERGENCY_DRAINAGE("Emergency Drainage"),
    DO_NOT_WATER("Do Not Water"),
    POSTPONE_WATERING("Postpone Watering (peak solar hours)"),
    HEAVY_WATERING("Heavy Watering"),
    LIGHT_WATERING("Light Watering"),
    NO_ACTION("No Action");

    private final String label;

    Recommendation(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
