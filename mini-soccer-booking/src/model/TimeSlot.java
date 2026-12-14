package model;

public class TimeSlot {
    private String date;
    private int startHour;
    private int durationHours;

    public TimeSlot(String date, int startHour, int durationHours) {
        this.date = date;
        this.startHour = startHour;
        this.durationHours = durationHours;
    }

    public String getDate() {
        return date;
    }

    public int getStartHour() {
        return startHour;
    }

    public int getDurationHours() {
        return durationHours;
    }

    public int getEndHour() {
        return startHour + durationHours;
    }

    public boolean isValid() {
        if (date == null || date.equals("")) {
            return false;
        }
        if (startHour < 6 || startHour > 22) {
            return false;
        }
        if (durationHours < 1 || getEndHour() > 23) {
            return false;
        }
        return true;
    }

    public boolean isOverlapping(TimeSlot other) {
        if (!this.date.equals(other.date)) {
            return false;
        }
        return this.startHour < other.getEndHour() && other.startHour < this.getEndHour();
    }

    public String getInfo() {
        return date + " (" + startHour + ":00 - " + getEndHour() + ":00, " + durationHours + " jam)";
    }
}
