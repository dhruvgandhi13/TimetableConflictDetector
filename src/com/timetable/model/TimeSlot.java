package com.timetable.model;

import java.util.Objects;

/**
 * Represents a discrete academic teaching period (time slot).
 */
public class TimeSlot {
    private int slotNumber;
    private String timeRange;

    public TimeSlot(int slotNumber, String timeRange) {
        this.slotNumber = slotNumber;
        this.timeRange = timeRange;
    }

    public int getSlotNumber() {
        return slotNumber;
    }

    public void setSlotNumber(int slotNumber) {
        this.slotNumber = slotNumber;
    }

    public String getTimeRange() {
        return timeRange;
    }

    public void setTimeRange(String timeRange) {
        this.timeRange = timeRange;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TimeSlot timeSlot = (TimeSlot) o;
        return slotNumber == timeSlot.slotNumber;
    }

    @Override
    public int hashCode() {
        return Objects.hash(slotNumber);
    }

    @Override
    public String toString() {
        return "Slot " + slotNumber + " (" + timeRange + ")";
    }
}
