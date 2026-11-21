package com.timetable.model;

import java.util.Objects;

/**
 * Represents a scheduled academic session.
 * Connects Day, TimeSlot, Subject, Teacher, Classroom, and StudentBatch.
 * Implements Comparable to enable natural chronological sorting (PDF syllabus requirement).
 */
public class TimetableEntry implements Comparable<TimetableEntry> {
    private String entryId;
    private DayOfWeek day;
    private TimeSlot slot;
    private Subject subject;
    private Teacher teacher;
    private Classroom classroom;
    private StudentBatch batch;

    public TimetableEntry(String entryId, DayOfWeek day, TimeSlot slot, 
                          Subject subject, Teacher teacher, 
                          Classroom classroom, StudentBatch batch) {
        this.entryId = entryId;
        this.day = day;
        this.slot = slot;
        this.subject = subject;
        this.teacher = teacher;
        this.classroom = classroom;
        this.batch = batch;
    }

    public String getEntryId() {
        return entryId;
    }

    public void setEntryId(String entryId) {
        this.entryId = entryId;
    }

    public DayOfWeek getDay() {
        return day;
    }

    public void setDay(DayOfWeek day) {
        this.day = day;
    }

    public TimeSlot getSlot() {
        return slot;
    }

    public void setSlot(TimeSlot slot) {
        this.slot = slot;
    }

    public Subject getSubject() {
        return subject;
    }

    public void setSubject(Subject subject) {
        this.subject = subject;
    }

    public Teacher getTeacher() {
        return teacher;
    }

    public void setTeacher(Teacher teacher) {
        this.teacher = teacher;
    }

    public Classroom getClassroom() {
        return classroom;
    }

    public void setClassroom(Classroom classroom) {
        this.classroom = classroom;
    }

    public StudentBatch getBatch() {
        return batch;
    }

    public void setBatch(StudentBatch batch) {
        this.batch = batch;
    }

    /**
     * Chronological comparison:
     * 1. Day of the week (Monday -> Friday)
     * 2. Slot number (Slot 1 -> Slot 7)
     * 3. Batch ID
     */
    @Override
    public int compareTo(TimetableEntry other) {
        if (other == null) return 1;
        int dayComparison = Integer.compare(this.day.ordinal(), other.day.ordinal());
        if (dayComparison != 0) return dayComparison;

        int slotComparison = Integer.compare(this.slot.getSlotNumber(), other.slot.getSlotNumber());
        if (slotComparison != 0) return slotComparison;

        return this.batch.getBatchId().compareToIgnoreCase(other.batch.getBatchId());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TimetableEntry that = (TimetableEntry) o;
        return Objects.equals(entryId, that.entryId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(entryId);
    }

    @Override
    public String toString() {
        return String.format("[%s] %-9s | Slot %d (%s) | %-8s | %-12s | Room: %-6s | Batch: %s",
                entryId, day.getFullName(), slot.getSlotNumber(), slot.getTimeRange(),
                subject.getTitle(), teacher.getShortCode(), classroom.getRoomNumber(), batch.getBatchId());
    }
}
