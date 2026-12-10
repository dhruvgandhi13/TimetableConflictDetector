package com.timetable.service;

import com.timetable.exception.*;
import com.timetable.model.*;

import java.util.List;
import java.util.Map;

/**
 * Interface defining timetable operations, conflict detection, search, and reporting.
 * Demonstrates Abstraction and Interface-driven design.
 */
public interface TimetableService {

    /**
     * Attempts to schedule a new timetable entry and persist it via JDBC.
     * Must validate against teacher, classroom, and batch clashes before adding.
     */
    void addEntry(TimetableEntry entry) throws TimetableException;

    /**
     * Updates/reschedules an existing timetable entry after verifying no conflicts occur.
     */
    boolean updateEntry(TimetableEntry entry) throws TimetableException;

    /**
     * Checks if a candidate entry causes any conflict with existing schedule.
     */
    void checkConflicts(TimetableEntry entry) throws TeacherClashException, ClassroomClashException, BatchClashException;

    /**
     * Removes an entry by its ID from both memory and database.
     */
    boolean removeEntry(String entryId) throws TimetableException;

    /**
     * Returns all scheduled entries sorted chronologically.
     */
    List<TimetableEntry> getAllEntries();

    /**
     * Finds a specific entry by ID.
     */
    TimetableEntry findEntryById(String entryId);

    /**
     * Searches timetable by student batch ID (e.g., G-13).
     */
    List<TimetableEntry> getEntriesByBatch(String batchId);

    /**
     * Searches timetable by teacher short code or name.
     */
    List<TimetableEntry> getEntriesByTeacher(String teacherQuery);

    /**
     * Searches timetable by subject title or code.
     */
    List<TimetableEntry> getEntriesBySubject(String subjectQuery);

    /**
     * Finds all unoccupied classrooms on a given day and time slot.
     */
    List<Classroom> getFreeClassrooms(DayOfWeek day, TimeSlot slot);

    /**
     * Finds all teachers available (not teaching) on a given day and time slot.
     */
    List<Teacher> getAvailableTeachers(DayOfWeek day, TimeSlot slot);

    /**
     * Finds free slots for a specific student batch on a given day.
     */
    List<TimeSlot> getFreeSlotsForBatch(String batchId, DayOfWeek day);

    /**
     * Audits all existing entries in bulk and returns formatted clash warnings.
     */
    List<String> auditAllClashes();

    /**
     * Returns weekly lecture hours per teacher via SQL aggregate query.
     */
    Map<String, Integer> getTeacherWorkloadHours() throws TimetableException;

    /**
     * Resets the database schedule back to default demo data.
     */
    void resetToDefault() throws TimetableException;
}
