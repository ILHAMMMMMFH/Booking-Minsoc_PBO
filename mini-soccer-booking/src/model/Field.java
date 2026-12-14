package model;

public class Field {
    private String fieldId;
    private String fieldName;
    private String surfaceType;
    private double baseRatePerHour;
    private boolean available;

    public Field(String fieldId, String fieldName, String surfaceType, double baseRatePerHour) {
        this.fieldId = fieldId;
        this.fieldName = fieldName;
        this.surfaceType = surfaceType;
        this.baseRatePerHour = baseRatePerHour;
        this.available = true;
    }

    public String getFieldId() {
        return fieldId;
    }

    public String getFieldName() {
        return fieldName;
    }

    public String getSurfaceType() {
        return surfaceType;
    }

    public double getBaseRatePerHour() {
        return baseRatePerHour;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    // Dependency ke TimeSlot
    public double calculateCost(TimeSlot slot) {
        return baseRatePerHour * slot.getDurationHours();
    }
}
