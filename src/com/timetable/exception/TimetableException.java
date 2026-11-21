package com.timetable.exception;

/**
 * Base checked exception class for all timetable scheduling and conflict errors.
 * Demonstrates Custom Exception Hierarchy and Exception Propagation.
 */
public class TimetableException extends Exception {
    public TimetableException(String message) {
        super(message);
    }

    public TimetableException(String message, Throwable cause) {
        super(message, cause);
    }
}
