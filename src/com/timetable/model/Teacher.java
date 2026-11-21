package com.timetable.model;

import java.util.Objects;

/**
 * Concrete class representing a faculty member/instructor.
 * Inherits common attributes from Person.
 */
public class Teacher extends Person {
    private String department;
    private String shortCode; // e.g. "Dr. SKD", "Dr. SS", "Dr. SB"

    public Teacher(String id, String name, String email, String department, String shortCode) {
        super(id, name, email);
        this.department = department;
        this.shortCode = shortCode;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getShortCode() {
        return shortCode;
    }

    public void setShortCode(String shortCode) {
        this.shortCode = shortCode;
    }

    @Override
    public String getRoleDescription() {
        return "Faculty Member in Department of " + department;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Teacher teacher = (Teacher) o;
        return Objects.equals(getId(), teacher.getId()) ||
               (shortCode != null && shortCode.equalsIgnoreCase(teacher.shortCode));
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId(), shortCode != null ? shortCode.toLowerCase() : "");
    }

    @Override
    public String toString() {
        return getName() + " [" + shortCode + "]";
    }
}
