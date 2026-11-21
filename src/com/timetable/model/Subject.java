package com.timetable.model;

import java.util.Objects;

/**
 * Represents an academic subject/course.
 */
public class Subject {
    private String code;       // e.g. "25CSE0202"
    private String title;      // e.g. "JAVA", "DBMS", "CN", "FEE-II"
    private int credits;       // e.g. 4
    private boolean isLabSubject;

    public Subject(String code, String title, int credits, boolean isLabSubject) {
        this.code = code;
        this.title = title;
        this.credits = credits;
        this.isLabSubject = isLabSubject;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getCredits() {
        return credits;
    }

    public void setCredits(int credits) {
        this.credits = credits;
    }

    public boolean isLabSubject() {
        return isLabSubject;
    }

    public void setLabSubject(boolean labSubject) {
        isLabSubject = labSubject;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Subject subject = (Subject) o;
        return Objects.equals(code != null ? code.toUpperCase() : null, 
                              subject.code != null ? subject.code.toUpperCase() : null) ||
               Objects.equals(title != null ? title.toUpperCase() : null, 
                              subject.title != null ? subject.title.toUpperCase() : null);
    }

    @Override
    public int hashCode() {
        return Objects.hash(title != null ? title.toUpperCase() : "");
    }

    @Override
    public String toString() {
        return title + " [" + code + "]";
    }
}
