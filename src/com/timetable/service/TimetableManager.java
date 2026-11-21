package com.timetable.service;

import com.timetable.exception.*;
import com.timetable.model.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Concrete implementation of TimetableService.
 * Manages in-memory storage using ArrayList and Collections,
 * enforces conflict detection rules, and executes search queries.
 */
public class TimetableManager implements TimetableService {

    private final List<TimetableEntry> entries;
    private final List<Teacher> registeredTeachers;
    private final List<Classroom> registeredClassrooms;
    private final List<Subject> registeredSubjects;
    private final List<StudentBatch> registeredBatches;
    private final List<TimeSlot> standardTimeSlots;

    public TimetableManager() {
        this.entries = new ArrayList<>();
        this.registeredTeachers = new ArrayList<>();
        this.registeredClassrooms = new ArrayList<>();
        this.registeredSubjects = new ArrayList<>();
        this.registeredBatches = new ArrayList<>();
        this.standardTimeSlots = new ArrayList<>();

        initializeCatalog();
    }

    /**
     * Initializes default Chitkara University academic resources
     * based on actual 3rd-Semester CSE timetable schedules.
     */
    private void initializeCatalog() {
        // Standard Periods (Slots 1 to 7)
        standardTimeSlots.add(new TimeSlot(1, "09:10 - 10:00"));
        standardTimeSlots.add(new TimeSlot(2, "10:00 - 10:50"));
        standardTimeSlots.add(new TimeSlot(3, "10:50 - 11:40"));
        standardTimeSlots.add(new TimeSlot(4, "11:40 - 12:30"));
        standardTimeSlots.add(new TimeSlot(5, "12:30 - 01:20"));
        standardTimeSlots.add(new TimeSlot(6, "01:20 - 02:10"));
        standardTimeSlots.add(new TimeSlot(7, "02:10 - 03:00"));

        // Teachers (matching timetable initials & full names)
        registeredTeachers.add(new Teacher("T101", "Dr. Sanjeev Kumar", "sanjeev.k@chitkara.edu.in", "CSE", "Dr.SKD"));
        registeredTeachers.add(new Teacher("T102", "Dr. Sheifali Sharma", "sheifali.s@chitkara.edu.in", "CSE", "Dr.SS"));
        registeredTeachers.add(new Teacher("T103", "Dr. Shalu Bansal", "shalu.b@chitkara.edu.in", "CSE", "Dr.SB"));
        registeredTeachers.add(new Teacher("T104", "Dr. Amanpreet Kaur", "amanpreet.k@chitkara.edu.in", "CSE", "Dr.AK"));
        registeredTeachers.add(new Teacher("T105", "Er. Pooja Sharma", "pooja.s@chitkara.edu.in", "CSE", "Er.PS"));

        // Classrooms & Labs
        registeredClassrooms.add(new Classroom("TG-203", "Turing Block", 70, false));
        registeredClassrooms.add(new Classroom("TG-204", "Turing Block", 70, false));
        registeredClassrooms.add(new Classroom("TG-301", "Turing Block", 75, false));
        registeredClassrooms.add(new Classroom("CL-01", "Turing Block Labs", 40, true));
        registeredClassrooms.add(new Classroom("CL-02", "Turing Block Labs", 40, true));

        // Subjects (from student syllabus & timetable)
        registeredSubjects.add(new Subject("25CSE0202", "JAVA", 4, false));
        registeredSubjects.add(new Subject("25CSE0203", "DBMS", 4, false));
        registeredSubjects.add(new Subject("25CSE0204", "CN", 3, false));
        registeredSubjects.add(new Subject("25CSE0205", "FEE-II", 3, false));
        registeredSubjects.add(new Subject("25CSE0206", "CN Lab", 2, true));

        // Student Batches
        registeredBatches.add(new StudentBatch("G-13", 3, 65));
        registeredBatches.add(new StudentBatch("G-14", 3, 65));
        registeredBatches.add(new StudentBatch("G-15", 3, 60));
    }

    @Override
    public void addEntry(TimetableEntry entry) throws TeacherClashException, ClassroomClashException, BatchClashException, ValidationException {
        if (entry == null) {
            throw new ValidationException("Timetable entry cannot be null.");
        }
        if (entry.getDay() == null || entry.getSlot() == null || entry.getTeacher() == null 
                || entry.getClassroom() == null || entry.getSubject() == null || entry.getBatch() == null) {
            throw new ValidationException("All fields (Day, Slot, Teacher, Classroom, Subject, Batch) are mandatory.");
        }

        // Check for any clashes with existing sessions
        checkConflicts(entry);

        // If no exception was thrown, add the entry
        entries.add(entry);
        Collections.sort(entries); // Sort chronologically using Comparable implementation
    }

    @Override
    public void checkConflicts(TimetableEntry candidate) throws TeacherClashException, ClassroomClashException, BatchClashException {
        for (TimetableEntry existing : entries) {
            // Ignore comparing an entry against itself (useful during updates)
            if (candidate.getEntryId() != null && candidate.getEntryId().equalsIgnoreCase(existing.getEntryId())) {
                continue;
            }

            // Only check conflicts if day and time slot are identical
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
    public boolean removeEntry(String entryId) {
        if (entryId == null) return false;
        return entries.removeIf(e -> e.getEntryId().equalsIgnoreCase(entryId.trim()));
    }

    @Override
    public List<TimetableEntry> getAllEntries() {
        return new ArrayList<>(entries);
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
        if (teacherQuery == null) return Collections.emptyList();
        String q = teacherQuery.trim().toLowerCase();
        return entries.stream()
                .filter(e -> e.getTeacher().getName().toLowerCase().contains(q) ||
                             e.getTeacher().getShortCode().toLowerCase().contains(q) ||
                             e.getTeacher().getId().equalsIgnoreCase(q))
                .sorted()
                .collect(Collectors.toList());
    }

    @Override
    public List<TimetableEntry> getEntriesBySubject(String subjectQuery) {
        if (subjectQuery == null) return Collections.emptyList();
        String q = subjectQuery.trim().toLowerCase();
        return entries.stream()
                .filter(e -> e.getSubject().getTitle().toLowerCase().contains(q) ||
                             e.getSubject().getCode().toLowerCase().contains(q))
                .sorted()
                .collect(Collectors.toList());
    }

    @Override
    public List<Classroom> getFreeClassrooms(DayOfWeek day, TimeSlot slot) {
        if (day == null || slot == null) return new ArrayList<>(registeredClassrooms);

        // Find set of classrooms booked during this day & slot
        Set<String> occupiedRoomNumbers = entries.stream()
                .filter(e -> e.getDay() == day && e.getSlot().getSlotNumber() == slot.getSlotNumber())
                .map(e -> e.getClassroom().getRoomNumber().toUpperCase())
                .collect(Collectors.toSet());

        // Free classrooms = registeredClassrooms - occupied
        return registeredClassrooms.stream()
                .filter(c -> !occupiedRoomNumbers.contains(c.getRoomNumber().toUpperCase()))
                .collect(Collectors.toList());
    }

    @Override
    public List<Teacher> getAvailableTeachers(DayOfWeek day, TimeSlot slot) {
        if (day == null || slot == null) return new ArrayList<>(registeredTeachers);

        // Find set of teacher IDs busy during this day & slot
        Set<String> busyTeacherCodes = entries.stream()
                .filter(e -> e.getDay() == day && e.getSlot().getSlotNumber() == slot.getSlotNumber())
                .map(e -> e.getTeacher().getShortCode().toUpperCase())
                .collect(Collectors.toSet());

        // Free teachers = registeredTeachers - busy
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
    public void clearAll() {
        entries.clear();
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
