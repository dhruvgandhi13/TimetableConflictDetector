package com.timetable.exception;

/**
 * Thrown when user inputs invalid data (e.g. invalid slot, missing fields, unknown entity).
 */
public class ValidationException extends TimetableException {
    public ValidationException(String message) {
        super(message);
    }
}
