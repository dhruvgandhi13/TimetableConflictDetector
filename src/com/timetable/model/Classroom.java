package com.timetable.model;

import java.util.Objects;

/**
 * Represents a physical teaching facility (lecture hall or laboratory).
 */
public class Classroom {
    private String roomNumber;  // e.g. "TG-203"
    private String block;       // e.g. "Turing Block"
    private int capacity;       // e.g. 70
    private boolean isLab;      // true if computer lab

    public Classroom(String roomNumber, String block, int capacity, boolean isLab) {
        this.roomNumber = roomNumber;
        this.block = block;
        this.capacity = capacity;
        this.isLab = isLab;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

    public String getBlock() {
        return block;
    }

    public void setBlock(String block) {
        this.block = block;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public boolean isLab() {
        return isLab;
    }

    public void setLab(boolean lab) {
        isLab = lab;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Classroom classroom = (Classroom) o;
        return Objects.equals(roomNumber != null ? roomNumber.toUpperCase() : null, 
                              classroom.roomNumber != null ? classroom.roomNumber.toUpperCase() : null);
    }

    @Override
    public int hashCode() {
        return Objects.hash(roomNumber != null ? roomNumber.toUpperCase() : "");
    }

    @Override
    public String toString() {
        return roomNumber + " (" + (isLab ? "Lab" : "Hall") + ", Cap: " + capacity + ")";
    }
}
