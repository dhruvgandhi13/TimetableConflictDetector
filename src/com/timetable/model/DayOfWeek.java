package com.timetable.model;

/**
 * Enumeration representing working days of the academic week.
 */
public enum DayOfWeek {
    MONDAY("Mo", "Monday"),
    TUESDAY("Tu", "Tuesday"),
    WEDNESDAY("We", "Wednesday"),
    THURSDAY("Th", "Thursday"),
    FRIDAY("Fr", "Friday");

    private final String shortName;
    private final String fullName;

    DayOfWeek(String shortName, String fullName) {
        this.shortName = shortName;
        this.fullName = fullName;
    }

    public String getShortName() {
        return shortName;
    }

    public String getFullName() {
        return fullName;
    }

    public static DayOfWeek fromString(String input) {
        if (input == null) return null;
        String trimmed = input.trim().toUpperCase();
        for (DayOfWeek day : values()) {
            if (day.name().equalsIgnoreCase(trimmed) || 
                day.shortName.equalsIgnoreCase(trimmed) || 
                day.fullName.equalsIgnoreCase(trimmed)) {
                return day;
            }
        }
        return null;
    }
}
