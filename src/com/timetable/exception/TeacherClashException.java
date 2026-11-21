package com.timetable.exception;

import com.timetable.model.TimetableEntry;

/**
 * Thrown when a teacher is assigned to two different classes or rooms at the same day and time slot.
 */
public class TeacherClashException extends TimetableException {
    private final TimetableEntry conflictingEntry;

    public TeacherClashException(String message, TimetableEntry conflictingEntry) {
        super(message);
        this.conflictingEntry = conflictingEntry;
    }

    public TimetableEntry getConflictingEntry() {
        return conflictingEntry;
    }
}
