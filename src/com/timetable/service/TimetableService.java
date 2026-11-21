package com.timetable.service;

import com.timetable.exception.*;
import com.timetable.model.*;

import java.util.List;

/**
 * Interface defining timetable operations, conflict detection, search, and reporting.
 * Demonstrates Abstraction and Interface-driven design.
 */
public interface TimetableService {

    /**
     * Attempts to schedule a new timetable entry.
     * Must validate against teacher, classroom, and batch clashes before adding.
     */
    void addEntry(TimetableEntry entry) throws TeacherClashException, ClassroomClashException, BatchClashException, ValidationException;

    /**
     * Checks if a candidate entry causes any conflict with existing schedule.
     */
    void checkConflicts(TimetableEntry entry) throws TeacherClashException, ClassroomClashException, BatchClashException;

    /**
     * Removes an entry by its ID.
     */
    boolean removeEntry(String entryId);

    /**
     * Returns all scheduled entries sorted chronologically.
     */
    List<TimetableEntry> getAllEntries();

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
     * Resets/clears all schedule entries.
     */
    void clearAll();
}
