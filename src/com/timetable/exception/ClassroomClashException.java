package com.timetable.exception;

import com.timetable.model.TimetableEntry;

/**
 * Thrown when a classroom/room is double-booked by different teachers or batches at the same day and time slot.
 */
public class ClassroomClashException extends TimetableException {
    private final TimetableEntry conflictingEntry;

    public ClassroomClashException(String message, TimetableEntry conflictingEntry) {
        super(message);
        this.conflictingEntry = conflictingEntry;
    }

    public TimetableEntry getConflictingEntry() {
        return conflictingEntry;
    }
}
