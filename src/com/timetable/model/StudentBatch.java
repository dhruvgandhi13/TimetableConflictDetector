package com.timetable.model;

import java.util.Objects;

/**
 * Represents a student group/cohort (e.g. G-13, G-14).
 */
public class StudentBatch {
    private String batchId;      // e.g. "G-13"
    private int semester;        // e.g. 3
    private int studentCount;    // e.g. 65

    public StudentBatch(String batchId, int semester, int studentCount) {
        this.batchId = batchId;
        this.semester = semester;
        this.studentCount = studentCount;
    }

    public String getBatchId() {
        return batchId;
    }

    public void setBatchId(String batchId) {
        this.batchId = batchId;
    }

    public int getSemester() {
        return semester;
    }

    public void setSemester(int semester) {
        this.semester = semester;
    }

    public int getStudentCount() {
        return studentCount;
    }

    public void setStudentCount(int studentCount) {
        this.studentCount = studentCount;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        StudentBatch that = (StudentBatch) o;
        return Objects.equals(batchId != null ? batchId.toUpperCase() : null, 
                              that.batchId != null ? that.batchId.toUpperCase() : null);
    }

    @Override
    public int hashCode() {
        return Objects.hash(batchId != null ? batchId.toUpperCase() : "");
    }

    @Override
    public String toString() {
        return "Batch " + batchId + " (Sem " + semester + ")";
    }
}
