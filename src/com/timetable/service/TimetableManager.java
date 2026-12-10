package com.timetable.service;

import com.timetable.db.DatabaseConnection;
import com.timetable.db.TimetableDAO;
import com.timetable.exception.*;
import com.timetable.model.*;

import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Concrete implementation of TimetableService backed by JDBC relational persistence.
 * Enforces conflict detection rules in business logic and delegates CRUD operations
 * to TimetableDAO using PreparedStatement and ResultSet mapping.
 */
public class TimetableManager implements TimetableService {

    private final TimetableDAO dao;
    private final DatabaseConnection dbConnection;

    private final List<TimetableEntry> entries;
    private final List<Teacher> registeredTeachers;
    private final List<Classroom> registeredClassrooms;
    private final List<Subject> registeredSubjects;
    private final List<StudentBatch> registeredBatches;
    private final List<TimeSlot> standardTimeSlots;

    public TimetableManager() throws TimetableException {
        this(new DatabaseConnection());
    }

    public TimetableManager(DatabaseConnection dbConnection) throws TimetableException {
        this.dbConnection = dbConnection;
        this.dao = new TimetableDAO(dbConnection);
        this.entries = new ArrayList<>();
        this.registeredTeachers = new ArrayList<>();
        this.registeredClassrooms = new ArrayList<>();
        this.registeredSubjects = new ArrayList<>();
        this.registeredBatches = new ArrayList<>();
        this.standardTimeSlots = new ArrayList<>();

        initializeAndLoadFromDatabase();
    }

    private void initializeAndLoadFromDatabase() throws TimetableException {
        try {
            dao.initializeDatabase();
            dao.seedDefaultDataIfEmpty();
            reloadAllFromDatabase();
        } catch (SQLException e) {
            throw new TimetableException("Failed to initialize JDBC database: " + e.getMessage(), e);
        }
    }

    /**
     * Synchronizes in-memory collections with the relational database tables.
     */
    public void reloadAllFromDatabase() throws SQLException {
        standardTimeSlots.clear();
        standardTimeSlots.addAll(dao.getAllTimeSlots());

        registeredTeachers.clear();
        registeredTeachers.addAll(dao.getAllTeachers());

        registeredClassrooms.clear();
        registeredClassrooms.addAll(dao.getAllClassrooms());

        registeredSubjects.clear();
        registeredSubjects.addAll(dao.getAllSubjects());

        registeredBatches.clear();
        registeredBatches.addAll(dao.getAllBatches());

        entries.clear();
        entries.addAll(dao.getAllEntries());
        Collections.sort(entries);
    }

    @Override
    public void addEntry(TimetableEntry entry) throws TimetableException {
        validateEntryFields(entry);

        if (findEntryById(entry.getEntryId()) != null) {
            throw new ValidationException("An entry with ID '" + entry.getEntryId() + "' already exists.");
        }

        // Check for teacher, classroom, and batch clashes
        checkConflicts(entry);

        // Persist to relational database via JDBC PreparedStatement
        try {
            dao.insertEntry(entry);
            entries.add(entry);
            Collections.sort(entries);
        } catch (SQLException e) {
            throw new TimetableException("Database error while inserting schedule entry: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean updateEntry(TimetableEntry updatedEntry) throws TimetableException {
        validateEntryFields(updatedEntry);

        TimetableEntry existing = findEntryById(updatedEntry.getEntryId());
        if (existing == null) {
            throw new ValidationException("No schedule entry found with ID: " + updatedEntry.getEntryId());
        }

        // Check conflicts against all other entries (checkConflicts ignores matching entryId)
        checkConflicts(updatedEntry);

        try {
            boolean updated = dao.updateEntry(updatedEntry);
            if (updated) {
                entries.removeIf(e -> e.getEntryId().equalsIgnoreCase(updatedEntry.getEntryId()));
                entries.add(updatedEntry);
                Collections.sort(entries);
            }
            return updated;
        } catch (SQLException e) {
            throw new TimetableException("Database error while updating schedule entry: " + e.getMessage(), e);
        }
    }

    private void validateEntryFields(TimetableEntry entry) throws ValidationException {
        if (entry == null) {
            throw new ValidationException("Timetable entry cannot be null.");
        }
        if (entry.getEntryId() == null || entry.getEntryId().trim().isEmpty()) {
            throw new ValidationException("Entry ID is mandatory.");
        }
        if (entry.getDay() == null || entry.getSlot() == null || entry.getTeacher() == null
                || entry.getClassroom() == null || entry.getSubject() == null || entry.getBatch() == null) {
            throw new ValidationException("All fields (Day, Slot, Teacher, Classroom, Subject, Batch) are mandatory.");
        }
    }

    @Override
    public void checkConflicts(TimetableEntry candidate)
            throws TeacherClashException, ClassroomClashException, BatchClashException {
        for (TimetableEntry existing : entries) {
            // Ignore comparing an entry against itself (essential during updates)
            if (candidate.getEntryId() != null && candidate.getEntryId().equalsIgnoreCase(existing.getEntryId())) {
                continue;
            }

            if (candidate.getDay() == existing.getDay() &&
                candidate.getSlot().getSlotNumber() == existing.getSlot().getSlotNumber()) {

                // 1. Teacher Clash Detection
                if (candidate.getTeacher().equals(existing.getTeacher())) {
                    String msg = String.format(
                        "TEACHER CLASH: %s is already scheduled on %s at %s with Batch %s in %s (Subject: %s).",
                        candidate.getTeacher().getShortCode(),
                        candidate.getDay().getFullName(),
                        candidate.getSlot().toString(),
                        existing.getBatch().getBatchId(),
                        existing.getClassroom().getRoomNumber(),
                        existing.getSubject().getTitle()
                    );
                    throw new TeacherClashException(msg, existing);
                }

                // 2. Classroom Clash Detection
                if (candidate.getClassroom().equals(existing.getClassroom())) {
                    String msg = String.format(
                        "CLASSROOM CLASH: Room %s is already occupied on %s at %s by Batch %s (Teacher: %s, Subject: %s).",
                        candidate.getClassroom().getRoomNumber(),
                        candidate.getDay().getFullName(),
                        candidate.getSlot().toString(),
                        existing.getBatch().getBatchId(),
                        existing.getTeacher().getShortCode(),
                        existing.getSubject().getTitle()
                    );
                    throw new ClassroomClashException(msg, existing);
                }

                // 3. Student Batch Clash Detection
                if (candidate.getBatch().equals(existing.getBatch())) {
                    String msg = String.format(
                        "BATCH CLASH: Batch %s is already attending %s with %s in %s on %s at %s.",
                        candidate.getBatch().getBatchId(),
                        existing.getSubject().getTitle(),
                        existing.getTeacher().getShortCode(),
                        existing.getClassroom().getRoomNumber(),
                        candidate.getDay().getFullName(),
                        candidate.getSlot().toString()
                    );
                    throw new BatchClashException(msg, existing);
                }
            }
        }
    }

    @Override
    public boolean removeEntry(String entryId) throws TimetableException {
        if (entryId == null || entryId.trim().isEmpty()) {
            return false;
        }
        try {
            boolean deleted = dao.deleteEntry(entryId.trim());
            if (deleted) {
                entries.removeIf(e -> e.getEntryId().equalsIgnoreCase(entryId.trim()));
            }
            return deleted;
        } catch (SQLException e) {
            throw new TimetableException("Database error while deleting schedule entry: " + e.getMessage(), e);
        }
    }

    @Override
    public List<TimetableEntry> getAllEntries() {
        return new ArrayList<>(entries);
    }

    @Override
    public TimetableEntry findEntryById(String entryId) {
        if (entryId == null) return null;
        return entries.stream()
                .filter(e -> e.getEntryId().equalsIgnoreCase(entryId.trim()))
                .findFirst().orElse(null);
    }

    @Override
    public List<TimetableEntry> getEntriesByBatch(String batchId) {
        if (batchId == null) return Collections.emptyList();
        return entries.stream()
                .filter(e -> e.getBatch().getBatchId().equalsIgnoreCase(batchId.trim()))
                .sorted()
                .collect(Collectors.toList());
    }

    @Override
    public List<TimetableEntry> getEntriesByTeacher(String teacherQuery) {
        if (teacherQuery == null || teacherQuery.trim().isEmpty()) return Collections.emptyList();
        try {
            List<TimetableEntry> results = dao.searchByTeacher(teacherQuery);
            Collections.sort(results);
            return results;
        } catch (SQLException e) {
            String q = teacherQuery.trim().toLowerCase();
            return entries.stream()
                    .filter(entry -> entry.getTeacher().getName().toLowerCase().contains(q) ||
                                     entry.getTeacher().getShortCode().toLowerCase().contains(q) ||
                                     entry.getTeacher().getId().equalsIgnoreCase(q))
                    .sorted()
                    .collect(Collectors.toList());
        }
    }

    @Override
    public List<TimetableEntry> getEntriesBySubject(String subjectQuery) {
        if (subjectQuery == null || subjectQuery.trim().isEmpty()) return Collections.emptyList();
        try {
            List<TimetableEntry> results = dao.searchBySubject(subjectQuery);
            Collections.sort(results);
            return results;
        } catch (SQLException e) {
            String q = subjectQuery.trim().toLowerCase();
            return entries.stream()
                    .filter(entry -> entry.getSubject().getTitle().toLowerCase().contains(q) ||
                                     entry.getSubject().getCode().toLowerCase().contains(q))
                    .sorted()
                    .collect(Collectors.toList());
        }
    }

    @Override
    public List<Classroom> getFreeClassrooms(DayOfWeek day, TimeSlot slot) {
        if (day == null || slot == null) return new ArrayList<>(registeredClassrooms);

        Set<String> occupiedRoomNumbers = entries.stream()
                .filter(e -> e.getDay() == day && e.getSlot().getSlotNumber() == slot.getSlotNumber())
                .map(e -> e.getClassroom().getRoomNumber().toUpperCase())
                .collect(Collectors.toSet());

        return registeredClassrooms.stream()
                .filter(c -> !occupiedRoomNumbers.contains(c.getRoomNumber().toUpperCase()))
                .collect(Collectors.toList());
    }

    @Override
    public List<Teacher> getAvailableTeachers(DayOfWeek day, TimeSlot slot) {
        if (day == null || slot == null) return new ArrayList<>(registeredTeachers);

        Set<String> busyTeacherCodes = entries.stream()
                .filter(e -> e.getDay() == day && e.getSlot().getSlotNumber() == slot.getSlotNumber())
                .map(e -> e.getTeacher().getShortCode().toUpperCase())
                .collect(Collectors.toSet());

        return registeredTeachers.stream()
                .filter(t -> !busyTeacherCodes.contains(t.getShortCode().toUpperCase()))
                .collect(Collectors.toList());
    }

    @Override
    public List<TimeSlot> getFreeSlotsForBatch(String batchId, DayOfWeek day) {
        if (batchId == null || day == null) return Collections.emptyList();

        Set<Integer> bookedSlotNumbers = entries.stream()
                .filter(e -> e.getBatch().getBatchId().equalsIgnoreCase(batchId.trim()) && e.getDay() == day)
                .map(e -> e.getSlot().getSlotNumber())
                .collect(Collectors.toSet());

        return standardTimeSlots.stream()
                .filter(slot -> !bookedSlotNumbers.contains(slot.getSlotNumber()))
                .collect(Collectors.toList());
    }

    @Override
    public List<String> auditAllClashes() {
        List<String> clashReports = new ArrayList<>();
        int count = entries.size();

        for (int i = 0; i < count; i++) {
            TimetableEntry a = entries.get(i);
            for (int j = i + 1; j < count; j++) {
                TimetableEntry b = entries.get(j);

                if (a.getDay() == b.getDay() && a.getSlot().getSlotNumber() == b.getSlot().getSlotNumber()) {
                    if (a.getTeacher().equals(b.getTeacher())) {
                        clashReports.add(String.format("TEACHER CLASH: %s double-booked at %s %s (Entries: %s & %s)",
                                a.getTeacher().getShortCode(), a.getDay().getShortName(), a.getSlot().toString(),
                                a.getEntryId(), b.getEntryId()));
                    }
                    if (a.getClassroom().equals(b.getClassroom())) {
                        clashReports.add(String.format("CLASSROOM CLASH: Room %s double-booked at %s %s (Entries: %s & %s)",
                                a.getClassroom().getRoomNumber(), a.getDay().getShortName(), a.getSlot().toString(),
                                a.getEntryId(), b.getEntryId()));
                    }
                    if (a.getBatch().equals(b.getBatch())) {
                        clashReports.add(String.format("BATCH CLASH: Batch %s double-booked at %s %s (Entries: %s & %s)",
                                a.getBatch().getBatchId(), a.getDay().getShortName(), a.getSlot().toString(),
                                a.getEntryId(), b.getEntryId()));
                    }
                }
            }
        }
        return clashReports;
    }

    @Override
    public Map<String, Integer> getTeacherWorkloadHours() throws TimetableException {
        try {
            return dao.getTeacherWorkloadHours();
        } catch (SQLException e) {
            throw new TimetableException("Database error calculating teacher workload: " + e.getMessage(), e);
        }
    }

    @Override
    public void resetToDefault() throws TimetableException {
        try {
            dao.resetToDefaultSchedule();
            reloadAllFromDatabase();
        } catch (SQLException e) {
            throw new TimetableException("Database error resetting schedule: " + e.getMessage(), e);
        }
    }

    /**
     * Generates the next unique sequential Entry ID (e.g. TT-301) based on existing DB records.
     */
    public String generateNextEntryId() {
        int maxNum = 300;
        for (TimetableEntry e : entries) {
            String id = e.getEntryId();
            if (id != null && id.toUpperCase().startsWith("TT-")) {
                try {
                    int num = Integer.parseInt(id.substring(3));
                    if (num > maxNum) {
                        maxNum = num;
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return "TT-" + (maxNum + 1);
    }

    public DatabaseConnection getDbConnection() {
        return dbConnection;
    }

    public TimetableDAO getDao() {
        return dao;
    }

    // Catalog Accessor Methods
    public List<Teacher> getRegisteredTeachers() { return registeredTeachers; }
    public List<Classroom> getRegisteredClassrooms() { return registeredClassrooms; }
    public List<Subject> getRegisteredSubjects() { return registeredSubjects; }
    public List<StudentBatch> getRegisteredBatches() { return registeredBatches; }
    public List<TimeSlot> getStandardTimeSlots() { return standardTimeSlots; }

    public Teacher findTeacherByShortCode(String code) {
        if (code == null) return null;
        return registeredTeachers.stream()
                .filter(t -> t.getShortCode().equalsIgnoreCase(code.trim()) || t.getName().equalsIgnoreCase(code.trim()))
                .findFirst().orElse(null);
    }

    public Classroom findClassroomByNumber(String roomNum) {
        if (roomNum == null) return null;
        return registeredClassrooms.stream()
                .filter(c -> c.getRoomNumber().equalsIgnoreCase(roomNum.trim()))
                .findFirst().orElse(null);
    }

    public Subject findSubjectByTitleOrCode(String query) {
        if (query == null) return null;
        return registeredSubjects.stream()
                .filter(s -> s.getTitle().equalsIgnoreCase(query.trim()) || s.getCode().equalsIgnoreCase(query.trim()))
                .findFirst().orElse(null);
    }

    public StudentBatch findBatchById(String batchId) {
        if (batchId == null) return null;
        return registeredBatches.stream()
                .filter(b -> b.getBatchId().equalsIgnoreCase(batchId.trim()))
                .findFirst().orElse(null);
    }

    public TimeSlot findTimeSlotByNumber(int slotNumber) {
        return standardTimeSlots.stream()
                .filter(s -> s.getSlotNumber() == slotNumber)
                .findFirst().orElse(null);
    }
}
