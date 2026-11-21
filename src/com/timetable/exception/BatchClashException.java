package com.timetable.exception;

import com.timetable.model.TimetableEntry;

/**
 * Thrown when a student batch is assigned to two different lectures at the same day and time slot.
 */
public class BatchClashException extends TimetableException {
    private final TimetableEntry conflictingEntry;

    public BatchClashException(String message, TimetableEntry conflictingEntry) {
        super(message);
        this.conflictingEntry = conflictingEntry;
    }

    public TimetableEntry getConflictingEntry() {
        return conflictingEntry;
    }
}
