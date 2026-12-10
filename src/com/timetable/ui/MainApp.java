package com.timetable.ui;

import com.timetable.exception.*;
import com.timetable.model.*;
import com.timetable.service.TimetableManager;

import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Main application console user interface.
 * Implements full CRUD operations backed by JDBC, conflict prevention,
 * SQL-powered search, free slot queries, weekly report generation,
 * workload analytics, and instant viva demonstration scenarios.
 */
public class MainApp {

    private final TimetableManager manager;
    private final Scanner scanner;

    public MainApp() throws TimetableException {
        this.manager = new TimetableManager();
        this.scanner = new Scanner(System.in);
    }

    public static void main(String[] args) {
        try {
            MainApp app = new MainApp();
            app.start();
        } catch (TimetableException e) {
            System.err.println("[FATAL DATABASE ERROR] " + e.getMessage());
            System.err.println("Please verify data/db.properties and ensure JDBC driver JARs are in lib/.");
        }
    }

    public void start() {
        System.out.println("============================================================================");
        System.out.println("   CHITKARA UNIVERSITY - CSE 3RD SEMESTER (BATCH 2025)");
        System.out.println("   PROJECT: AUTOMATED TIMETABLE CONFLICT DETECTOR & SCHEDULER (JDBC)");
        System.out.println("   Course Code: 25CSE0202 | Programming in Java Final Evaluation");
        System.out.println("============================================================================");
        System.out.println("[JDBC CONNECTED] " + manager.getDbConnection().getConnectionInfoSummary());
        System.out.println("[INFO] Loaded " + manager.getAllEntries().size() + " scheduled sessions from database.");

        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = readIntInput("Enter your choice (0-10): ");
            System.out.println();

            switch (choice) {
                case 1:
                    handleAddNewEntry();
                    break;
                case 2:
                    handleViewTimetables();
                    break;
                case 3:
                    handleUpdateEntry();
                    break;
                case 4:
                    handleDeleteEntry();
                    break;
                case 5:
                    handleConflictAudit();
                    break;
                case 6:
                    handleDisplayFreeSlotsAndResources();
                    break;
                case 7:
                    handleSearchSchedules();
                    break;
                case 8:
                    handleGenerateWeeklyReport();
                    break;
                case 9:
                    handleClashDemonstration();
                    break;
                case 10:
                    handleDatabaseStatusAndReset();
                    break;
                case 0:
                    System.out.println("All changes are safely persisted in the relational database via JDBC.");
                    System.out.println("Thank you for using Automated Timetable Conflict Detector. Goodbye!");
                    running = false;
                    break;
                default:
                    System.out.println("[ERROR] Invalid menu choice. Please select between 0 and 10.");
            }
            System.out.println();
        }
    }

    private void printMainMenu() {
        System.out.println("----------------------------------------------------------------------------");
        System.out.println(" MAIN MENU (JDBC PERSISTENCE ENABLED)");
        System.out.println("----------------------------------------------------------------------------");
        System.out.println("  1. Create New Schedule Entry (Conflict Check + JDBC INSERT)");
        System.out.println("  2. View Timetables (by Batch / Teacher / Classroom / Master)");
        System.out.println("  3. Update / Reschedule Existing Entry (Conflict Check + JDBC UPDATE)");
        System.out.println("  4. Delete / Cancel Schedule Entry (JDBC DELETE)");
        System.out.println("  5. Run Schedule Conflict Audit (Check for Clashes)");
        System.out.println("  6. Display Free Slots & Available Resources (Rooms / Teachers)");
        System.out.println("  7. Search Schedules (SQL Query by Teacher or Subject)");
        System.out.println("  8. Generate Weekly Timetable Grid & Teacher Workload Report");
        System.out.println("  9. Instant Viva/Evaluation Clash Demonstration (Test Cases)");
        System.out.println(" 10. Database Diagnostics (JDBC Metadata) & Reset Demo Data");
        System.out.println("  0. Exit System");
        System.out.println("----------------------------------------------------------------------------");
    }

    // =========================================================================
    // FEATURE 1 (CREATE): Add New Entry with Conflict Prevention + JDBC INSERT
    // =========================================================================
    private void handleAddNewEntry() {
        System.out.println("=== CREATE NEW SCHEDULE ENTRY ===");

        DayOfWeek selectedDay = promptDay();
        if (selectedDay == null) return;

        TimeSlot selectedSlot = promptSlot();
        if (selectedSlot == null) return;

        Subject selectedSubject = promptSubject();
        if (selectedSubject == null) return;

        Teacher selectedTeacher = promptTeacher();
        if (selectedTeacher == null) return;

        Classroom selectedRoom = promptClassroom();
        if (selectedRoom == null) return;

        StudentBatch selectedBatch = promptBatch();
        if (selectedBatch == null) return;

        String entryId = manager.generateNextEntryId();
        TimetableEntry newEntry = new TimetableEntry(entryId, selectedDay, selectedSlot,
                selectedSubject, selectedTeacher, selectedRoom, selectedBatch);

        try {
            manager.addEntry(newEntry);
            System.out.println("\n>>> SUCCESS: Session scheduled and persisted to database!");
            System.out.println("    " + newEntry);
        } catch (TeacherClashException e) {
            System.out.println("\n>>> [CONFLICT DETECTED - TEACHER CLASH]");
            System.out.println("    Reason: " + e.getMessage());
            System.out.println("    Action: Request rejected. Database unchanged.");
        } catch (ClassroomClashException e) {
            System.out.println("\n>>> [CONFLICT DETECTED - CLASSROOM CLASH]");
            System.out.println("    Reason: " + e.getMessage());
            System.out.println("    Action: Request rejected. Database unchanged.");
        } catch (BatchClashException e) {
            System.out.println("\n>>> [CONFLICT DETECTED - BATCH CLASH]");
            System.out.println("    Reason: " + e.getMessage());
            System.out.println("    Action: Request rejected. Database unchanged.");
        } catch (TimetableException e) {
            System.out.println("\n>>> [ERROR]: " + e.getMessage());
        }
    }

    // =========================================================================
    // FEATURE 2 (READ): View Timetables (Batch / Teacher / Room)
    // =========================================================================
    private void handleViewTimetables() {
        System.out.println("=== VIEW TIMETABLES ===");
        System.out.println("1. View by Student Batch (e.g., G-13)");
        System.out.println("2. View by Teacher (e.g., Dr.SKD, Dr.SS)");
        System.out.println("3. View by Classroom (e.g., TG-203)");
        System.out.println("4. View All Scheduled Sessions");
        int subChoice = readIntInput("Select view mode (1-4): ");

        List<TimetableEntry> result;
        String headerTitle;

        switch (subChoice) {
            case 1:
                System.out.print("Enter Batch ID (e.g. G-13, G-14): ");
                String batch = scanner.nextLine().trim();
                result = manager.getEntriesByBatch(batch);
                headerTitle = "TIMETABLE FOR BATCH: " + batch.toUpperCase();
                break;
            case 2:
                System.out.print("Enter Teacher Name or Code (e.g. Dr.SKD, SS, Shalu): ");
                String teacher = scanner.nextLine().trim();
                result = manager.getEntriesByTeacher(teacher);
                headerTitle = "SCHEDULE FOR TEACHER: " + teacher;
                break;
            case 3:
                System.out.print("Enter Room Number (e.g. TG-203, TG-204): ");
                String room = scanner.nextLine().trim();
                result = manager.getAllEntries().stream()
                        .filter(e -> e.getClassroom().getRoomNumber().equalsIgnoreCase(room))
                        .sorted()
                        .collect(Collectors.toList());
                headerTitle = "ROOM OCCUPANCY FOR: " + room.toUpperCase();
                break;
            case 4:
                result = manager.getAllEntries();
                headerTitle = "MASTER SCHEDULE (ALL ENTRIES)";
                break;
            default:
                System.out.println("[ERROR] Invalid choice.");
                return;
        }

        printEntriesTable(headerTitle, result);
    }

    // =========================================================================
    // FEATURE 3 (UPDATE): Reschedule Existing Entry via JDBC UPDATE
    // =========================================================================
    private void handleUpdateEntry() {
        System.out.println("=== UPDATE / RESCHEDULE EXISTING ENTRY ===");
        System.out.print("Enter Entry ID to reschedule (e.g. TT-101): ");
        String entryId = scanner.nextLine().trim();

        TimetableEntry existing = manager.findEntryById(entryId);
        if (existing == null) {
            System.out.println("[ERROR] No entry found with ID: " + entryId);
            return;
        }

        System.out.println("Current Entry: " + existing);
        System.out.println("\nEnter new Day & Time Slot (or re-select existing values):");
        DayOfWeek newDay = promptDay();
        if (newDay == null) return;

        TimeSlot newSlot = promptSlot();
        if (newSlot == null) return;

        Teacher newTeacher = promptTeacher();
        if (newTeacher == null) return;

        Classroom newRoom = promptClassroom();
        if (newRoom == null) return;

        TimetableEntry updated = new TimetableEntry(
                existing.getEntryId(),
                newDay,
                newSlot,
                existing.getSubject(),
                newTeacher,
                newRoom,
                existing.getBatch()
        );

        try {
            if (manager.updateEntry(updated)) {
                System.out.println("\n>>> SUCCESS: Entry " + existing.getEntryId() + " rescheduled in database!");
                System.out.println("    Updated: " + updated);
            } else {
                System.out.println("[WARNING] Entry could not be updated.");
            }
        } catch (TeacherClashException | ClassroomClashException | BatchClashException e) {
            System.out.println("\n>>> [RESCHEDULE REJECTED - CONFLICT DETECTED]");
            System.out.println("    Reason: " + e.getMessage());
        } catch (TimetableException e) {
            System.out.println("[ERROR] " + e.getMessage());
        }
    }

    // =========================================================================
    // FEATURE 4 (DELETE): Cancel/Remove Schedule Entry via JDBC DELETE
    // =========================================================================
    private void handleDeleteEntry() {
        System.out.println("=== DELETE / CANCEL SCHEDULE ENTRY ===");
        System.out.print("Enter Entry ID to delete (e.g. TT-205): ");
        String entryId = scanner.nextLine().trim();

        TimetableEntry existing = manager.findEntryById(entryId);
        if (existing == null) {
            System.out.println("[ERROR] No entry found with ID: " + entryId);
            return;
        }

        System.out.println("Found: " + existing);
        System.out.print("Confirm deletion from database? (y/n): ");
        String confirm = scanner.nextLine().trim();
        if (!confirm.equalsIgnoreCase("y") && !confirm.equalsIgnoreCase("yes")) {
            System.out.println("[INFO] Deletion cancelled.");
            return;
        }

        try {
            if (manager.removeEntry(entryId)) {
                System.out.println(">>> SUCCESS: Entry " + existing.getEntryId() + " removed from database.");
            } else {
                System.out.println("[ERROR] Could not remove entry.");
            }
        } catch (TimetableException e) {
            System.out.println("[ERROR] " + e.getMessage());
        }
    }

    // =========================================================================
    // FEATURE 5: Schedule Conflict Audit
    // =========================================================================
    private void handleConflictAudit() {
        System.out.println("=== SCHEDULE CONFLICT AUDIT ENGINE ===");
        System.out.println("Scanning database schedule for double-bookings across teachers, rooms, and batches...");
        List<String> clashes = manager.auditAllClashes();

        if (clashes.isEmpty()) {
            System.out.println(">>> AUDIT RESULT: PERFECT CLEAN SCHEDULE! 0 clashes detected.");
            System.out.println("    All teachers, rooms, and batches are conflict-free.");
        } else {
            System.out.println(">>> AUDIT WARNING: " + clashes.size() + " conflict(s) found in existing data:");
            for (int i = 0; i < clashes.size(); i++) {
                System.out.printf(" %d) %s\n", (i + 1), clashes.get(i));
            }
        }
    }

    // =========================================================================
    // FEATURE 6: Display Free Time Slots & Available Resources
    // =========================================================================
    private void handleDisplayFreeSlotsAndResources() {
        System.out.println("=== FREE TIME SLOTS & RESOURCE AVAILABILITY ===");
        System.out.println("1. Find Free Time Slots for a Student Batch");
        System.out.println("2. Find Free Classrooms at a Specific Day & Slot");
        System.out.println("3. Find Available (Free) Teachers at a Specific Day & Slot");
        int option = readIntInput("Choose option (1-3): ");

        switch (option) {
            case 1: {
                System.out.print("Enter Batch ID (e.g. G-13): ");
                String batchId = scanner.nextLine().trim();
                DayOfWeek day = promptDay();
                if (day == null) return;

                List<TimeSlot> freeSlots = manager.getFreeSlotsForBatch(batchId, day);
                System.out.printf("\nFree / Open Slots for Batch %s on %s:\n", batchId.toUpperCase(), day.getFullName());
                if (freeSlots.isEmpty()) {
                    System.out.println("  (No free slots found. Batch is fully scheduled on this day.)");
                } else {
                    for (TimeSlot s : freeSlots) {
                        System.out.printf("  * Slot %d -> %s\n", s.getSlotNumber(), s.getTimeRange());
                    }
                }
                break;
            }
            case 2: {
                DayOfWeek day = promptDay();
                TimeSlot slot = promptSlot();
                if (day == null || slot == null) return;

                List<Classroom> freeRooms = manager.getFreeClassrooms(day, slot);
                System.out.printf("\nFree / Vacant Classrooms on %s at Slot %d (%s):\n",
                        day.getFullName(), slot.getSlotNumber(), slot.getTimeRange());
                if (freeRooms.isEmpty()) {
                    System.out.println("  (All registered classrooms are currently occupied.)");
                } else {
                    for (Classroom c : freeRooms) {
                        System.out.printf("  [AVAILABLE] Room %-7s | %-18s | Capacity: %d\n",
                                c.getRoomNumber(), c.getBlock(), c.getCapacity());
                    }
                }
                break;
            }
            case 3: {
                DayOfWeek day = promptDay();
                TimeSlot slot = promptSlot();
                if (day == null || slot == null) return;

                List<Teacher> freeTeachers = manager.getAvailableTeachers(day, slot);
                System.out.printf("\nAvailable / Free Teachers on %s at Slot %d (%s):\n",
                        day.getFullName(), slot.getSlotNumber(), slot.getTimeRange());
                if (freeTeachers.isEmpty()) {
                    System.out.println("  (All faculty members are currently teaching.)");
                } else {
                    for (Teacher t : freeTeachers) {
                        System.out.printf("  [AVAILABLE] %-10s | %-22s | Dept: %s\n",
                                t.getShortCode(), t.getName(), t.getDepartment());
                    }
                }
                break;
            }
            default:
                System.out.println("[ERROR] Invalid option.");
        }
    }

    // =========================================================================
    // FEATURE 7: Search Schedules via JDBC Parameterized SQL Queries
    // =========================================================================
    private void handleSearchSchedules() {
        System.out.println("=== SEARCH SCHEDULES (SQL PARAMETERIZED QUERY) ===");
        System.out.println("1. Search by Teacher (e.g. Dr.SKD, Dr.SS, Dr.SB)");
        System.out.println("2. Search by Subject (e.g. JAVA, DBMS, CN, FEE-II)");
        int choice = readIntInput("Choose search criteria (1-2): ");

        if (choice == 1) {
            System.out.print("Enter teacher name or code: ");
            String q = scanner.nextLine().trim();
            List<TimetableEntry> matches = manager.getEntriesByTeacher(q);
            printEntriesTable("SQL SEARCH RESULTS FOR TEACHER: " + q, matches);
        } else if (choice == 2) {
            System.out.print("Enter subject title or code: ");
            String q = scanner.nextLine().trim();
            List<TimetableEntry> matches = manager.getEntriesBySubject(q);
            printEntriesTable("SQL SEARCH RESULTS FOR SUBJECT: " + q, matches);
        } else {
            System.out.println("[ERROR] Invalid search choice.");
        }
    }

    // =========================================================================
    // FEATURE 8: Generate Weekly Timetable Grid & Workload Summary Report
    // =========================================================================
    private void handleGenerateWeeklyReport() {
        System.out.print("Enter Batch ID for Weekly Grid Report (Default 'G-13'): ");
        String batchId = scanner.nextLine().trim();
        if (batchId.isEmpty()) {
            batchId = "G-13";
        }

        List<TimetableEntry> batchEntries = manager.getEntriesByBatch(batchId);
        if (batchEntries.isEmpty()) {
            System.out.println("[INFO] No sessions recorded for Batch " + batchId);
            return;
        }

        System.out.println("\n" + "=".repeat(119));
        System.out.printf("  WEEKLY TIMETABLE GRID: BATCH %s | CHITKARA UNIVERSITY (Total Sessions: %d)\n",
                batchId.toUpperCase(), batchEntries.size());
        System.out.println("=".repeat(119));

        Map<String, TimetableEntry> gridMap = new HashMap<>();
        for (TimetableEntry e : batchEntries) {
            String key = e.getDay().getShortName() + "-" + e.getSlot().getSlotNumber();
            gridMap.put(key, e);
        }

        System.out.printf("%-5s | %-14s | %-14s | %-14s | %-14s | %-14s | %-14s | %-14s |\n",
                "DAY", "SLOT 1", "SLOT 2", "SLOT 3", "SLOT 4", "SLOT 5", "SLOT 6", "SLOT 7");
        System.out.printf("%-5s | %-14s | %-14s | %-14s | %-14s | %-14s | %-14s | %-14s |\n",
                "", "09:10-10:00", "10:00-10:50", "10:50-11:40", "11:40-12:30", "12:30-01:20", "01:20-02:10", "02:10-03:00");
        System.out.println("-".repeat(119));

        for (DayOfWeek day : DayOfWeek.values()) {
            StringBuilder row = new StringBuilder();
            row.append(String.format("%-5s | ", day.getShortName()));

            for (int slotNum = 1; slotNum <= 7; slotNum++) {
                String key = day.getShortName() + "-" + slotNum;
                TimetableEntry entry = gridMap.get(key);
                if (entry != null) {
                    String cell = entry.getSubject().getTitle() + " (" + entry.getTeacher().getShortCode() + ")";
                    if (cell.length() > 14) cell = cell.substring(0, 14);
                    row.append(String.format("%-14s | ", cell));
                } else {
                    if (slotNum == 5) {
                        row.append(String.format("%-14s | ", "[ BREAK ]"));
                    } else {
                        row.append(String.format("%-14s | ", "- - -"));
                    }
                }
            }
            System.out.println(row);
        }
        System.out.println("=".repeat(119));

        // Teacher Workload Summary via SQL GROUP BY + COUNT
        try {
            System.out.println("\n--- FACULTY WEEKLY WORKLOAD SUMMARY (SQL GROUP BY QUERY) ---");
            Map<String, Integer> workload = manager.getTeacherWorkloadHours();
            for (Map.Entry<String, Integer> w : workload.entrySet()) {
                System.out.printf("  %-35s : %d hrs/week\n", w.getKey(), w.getValue());
            }
        } catch (TimetableException e) {
            System.out.println("[WARNING] Could not compute workload summary: " + e.getMessage());
        }
    }

    // =========================================================================
    // FEATURE 9: Instant Viva/Evaluation Demonstration Engine
    // =========================================================================
    private void handleClashDemonstration() {
        System.out.println("============================================================================");
        System.out.println("   INSTANT VIVA / EVALUATION DEMONSTRATION ENGINE");
        System.out.println("============================================================================");
        System.out.println("Select a predefined scenario to demonstrate conflict detection in real-time:");
        System.out.println(" 1. DEMO: Teacher Double-Booking Clash (Dr.SKD scheduled twice on Mon Slot 1)");
        System.out.println(" 2. DEMO: Classroom Double-Booking Clash (TG-203 double-booked on Tue Slot 1)");
        System.out.println(" 3. DEMO: Student Batch Clash (Batch G-13 double-booked on Wed Slot 1)");
        System.out.println(" 4. DEMO: Successful Non-Conflicting JDBC Insert (Batch G-15 in TG-301)");
        int testCase = readIntInput("Enter test scenario (1-4): ");

        switch (testCase) {
            case 1: {
                System.out.println("\n[TEST SCENARIO 1: TEACHER CLASH]");
                System.out.println("Context: Dr. SKD is ALREADY teaching JAVA to Batch G-13 in Room TG-203 on Monday Slot 1.");
                System.out.println("Action: Attempting to assign Dr. SKD to teach DBMS to Batch G-14 in Room TG-204 at Monday Slot 1...");

                Teacher drSkd = manager.findTeacherByShortCode("Dr.SKD");
                Classroom room204 = manager.findClassroomByNumber("TG-204");
                Subject dbms = manager.findSubjectByTitleOrCode("DBMS");
                StudentBatch batch14 = manager.findBatchById("G-14");
                TimeSlot slot1 = manager.findTimeSlotByNumber(1);

                TimetableEntry clashEntry = new TimetableEntry("TEST-CLASH-1", DayOfWeek.MONDAY, slot1, dbms, drSkd, room204, batch14);

                try {
                    manager.addEntry(clashEntry);
                    System.out.println("[FAILED] Error! Clash was not caught!");
                } catch (TeacherClashException e) {
                    System.out.println(">>> EXPECTED EXCEPTION CAUGHT: " + e.getClass().getSimpleName());
                    System.out.println("    Message: " + e.getMessage());
                    System.out.println(">>> RESULT: SUCCESSFUL TEST! Teacher double-booking was cleanly blocked.");
                } catch (Exception e) {
                    System.out.println("[UNEXPECTED EXCEPTION]: " + e);
                }
                break;
            }
            case 2: {
                System.out.println("\n[TEST SCENARIO 2: CLASSROOM CLASH]");
                System.out.println("Context: Room TG-203 is ALREADY occupied by Batch G-13 on Tuesday Slot 1.");
                System.out.println("Action: Attempting to assign Batch G-14 with Dr. AK to Room TG-203 at Tuesday Slot 1...");

                Teacher drAk = manager.findTeacherByShortCode("Dr.AK");
                Classroom room203 = manager.findClassroomByNumber("TG-203");
                Subject javaSub = manager.findSubjectByTitleOrCode("JAVA");
                StudentBatch batch14 = manager.findBatchById("G-14");
                TimeSlot slot1 = manager.findTimeSlotByNumber(1);

                TimetableEntry clashEntry = new TimetableEntry("TEST-CLASH-2", DayOfWeek.TUESDAY, slot1, javaSub, drAk, room203, batch14);

                try {
                    manager.addEntry(clashEntry);
                    System.out.println("[FAILED] Error! Clash was not caught!");
                } catch (ClassroomClashException e) {
                    System.out.println(">>> EXPECTED EXCEPTION CAUGHT: " + e.getClass().getSimpleName());
                    System.out.println("    Message: " + e.getMessage());
                    System.out.println(">>> RESULT: SUCCESSFUL TEST! Classroom collision was cleanly blocked.");
                } catch (Exception e) {
                    System.out.println("[UNEXPECTED EXCEPTION]: " + e);
                }
                break;
            }
            case 3: {
                System.out.println("\n[TEST SCENARIO 3: BATCH OVERLAP CLASH]");
                System.out.println("Context: Batch G-13 is ALREADY attending CN with Dr. SB in Room TG-203 on Wednesday Slot 1.");
                System.out.println("Action: Attempting to assign Batch G-13 to another class (FEE-II in Room TG-204) at Wednesday Slot 1...");

                Teacher drSs = manager.findTeacherByShortCode("Dr.SS");
                Classroom room204 = manager.findClassroomByNumber("TG-204");
                Subject feeSub = manager.findSubjectByTitleOrCode("FEE-II");
                StudentBatch batch13 = manager.findBatchById("G-13");
                TimeSlot slot1 = manager.findTimeSlotByNumber(1);

                TimetableEntry clashEntry = new TimetableEntry("TEST-CLASH-3", DayOfWeek.WEDNESDAY, slot1, feeSub, drSs, room204, batch13);

                try {
                    manager.addEntry(clashEntry);
                    System.out.println("[FAILED] Error! Clash was not caught!");
                } catch (BatchClashException e) {
                    System.out.println(">>> EXPECTED EXCEPTION CAUGHT: " + e.getClass().getSimpleName());
                    System.out.println("    Message: " + e.getMessage());
                    System.out.println(">>> RESULT: SUCCESSFUL TEST! Batch schedule overlap was cleanly blocked.");
                } catch (Exception e) {
                    System.out.println("[UNEXPECTED EXCEPTION]: " + e);
                }
                break;
            }
            case 4: {
                System.out.println("\n[TEST SCENARIO 4: NO CLASH / SUCCESSFUL JDBC SCHEDULING]");
                System.out.println("Context: Er. PS, Room TG-301, and Batch G-15 are all free on Wednesday Slot 2.");
                System.out.println("Action: Assigning Er. PS to teach DBMS to Batch G-15 in Room TG-301 at Wednesday Slot 2...");

                Teacher erPs = manager.findTeacherByShortCode("Er.PS");
                Classroom room301 = manager.findClassroomByNumber("TG-301");
                Subject dbms = manager.findSubjectByTitleOrCode("DBMS");
                StudentBatch batch15 = manager.findBatchById("G-15");
                TimeSlot slot2 = manager.findTimeSlotByNumber(2);

                try {
                    // Clean up previous demo run if present so demo is repeatable
                    if (manager.findEntryById("DEMO-OK-101") != null) {
                        manager.removeEntry("DEMO-OK-101");
                    }
                    TimetableEntry validEntry = new TimetableEntry("DEMO-OK-101", DayOfWeek.WEDNESDAY, slot2, dbms, erPs, room301, batch15);
                    manager.addEntry(validEntry);
                    System.out.println(">>> SCHEDULING CONFIRMED: No conflicts found! Saved to JDBC Database.");
                    System.out.println("    " + validEntry);
                    System.out.println(">>> VERIFYING VIA JDBC SELECT: " + manager.getDao().findByEntryId("DEMO-OK-101"));
                } catch (Exception e) {
                    System.out.println("[ERROR]: " + e.getMessage());
                }
                break;
            }
            default:
                System.out.println("[ERROR] Invalid test case selected.");
        }
    }

    // =========================================================================
    // FEATURE 10: JDBC Database Diagnostics & Reset Demo Data
    // =========================================================================
    private void handleDatabaseStatusAndReset() {
        System.out.println("=== JDBC DATABASE DIAGNOSTICS & MANAGEMENT ===");
        System.out.println("Connection Info : " + manager.getDbConnection().getConnectionInfoSummary());
        try {
            System.out.println("Table Row Counts:");
            System.out.println("  - teachers          : " + manager.getDao().countRows("teachers"));
            System.out.println("  - classrooms        : " + manager.getDao().countRows("classrooms"));
            System.out.println("  - subjects          : " + manager.getDao().countRows("subjects"));
            System.out.println("  - student_batches   : " + manager.getDao().countRows("student_batches"));
            System.out.println("  - time_slots        : " + manager.getDao().countRows("time_slots"));
            System.out.println("  - timetable_entries : " + manager.getDao().countRows("timetable_entries"));
        } catch (SQLException e) {
            System.out.println("[ERROR] Could not query table counts: " + e.getMessage());
        }

        System.out.println("\nOptions:");
        System.out.println(" 1. Reset Schedule to Default Chitkara G-13 / G-14 Demo Data");
        System.out.println(" 0. Back to Main Menu");
        int sub = readIntInput("Enter option: ");
        if (sub == 1) {
            try {
                manager.resetToDefault();
                System.out.println(">>> SUCCESS: Database schedule reset and reloaded ("
                        + manager.getAllEntries().size() + " sessions).");
            } catch (TimetableException e) {
                System.out.println("[ERROR] Reset failed: " + e.getMessage());
            }
        }
    }

    // =========================================================================
    // HELPER METHODS
    // =========================================================================
    private void printEntriesTable(String title, List<TimetableEntry> list) {
        System.out.println("\n" + "=".repeat(100));
        System.out.println("  " + title + " (Total: " + list.size() + ")");
        System.out.println("=".repeat(100));
        if (list.isEmpty()) {
            System.out.println("  (No matching records found)");
        } else {
            System.out.printf("%-8s | %-10s | %-16s | %-10s | %-14s | %-8s | %-6s\n",
                    "ID", "DAY", "TIME SLOT", "SUBJECT", "TEACHER", "ROOM", "BATCH");
            System.out.println("-".repeat(100));
            for (TimetableEntry e : list) {
                System.out.printf("%-8s | %-10s | %-16s | %-10s | %-14s | %-8s | %-6s\n",
                        e.getEntryId(),
                        e.getDay().getFullName(),
                        e.getSlot().getTimeRange(),
                        e.getSubject().getTitle(),
                        e.getTeacher().getShortCode(),
                        e.getClassroom().getRoomNumber(),
                        e.getBatch().getBatchId());
            }
        }
        System.out.println("=".repeat(100));
    }

    private DayOfWeek promptDay() {
        System.out.println("Select Day:");
        DayOfWeek[] days = DayOfWeek.values();
        for (int i = 0; i < days.length; i++) {
            System.out.printf(" %d. %s (%s)\n", (i + 1), days[i].getFullName(), days[i].getShortName());
        }
        int d = readIntInput("Enter day number (1-5): ");
        if (d < 1 || d > days.length) {
            System.out.println("[ERROR] Invalid day selected.");
            return null;
        }
        return days[d - 1];
    }

    private TimeSlot promptSlot() {
        System.out.println("\nSelect Time Slot:");
        List<TimeSlot> slots = manager.getStandardTimeSlots();
        for (TimeSlot ts : slots) {
            System.out.printf(" %d. %s\n", ts.getSlotNumber(), ts.getTimeRange());
        }
        int s = readIntInput("Enter slot number (1-7): ");
        TimeSlot slot = manager.findTimeSlotByNumber(s);
        if (slot == null) {
            System.out.println("[ERROR] Invalid slot number.");
            return null;
        }
        return slot;
    }

    private Subject promptSubject() {
        System.out.println("\nSelect Subject:");
        List<Subject> subjects = manager.getRegisteredSubjects();
        for (int i = 0; i < subjects.size(); i++) {
            System.out.printf(" %d. %s (%s)\n", (i + 1), subjects.get(i).getTitle(), subjects.get(i).getCode());
        }
        int subChoice = readIntInput("Enter subject choice (1-" + subjects.size() + "): ");
        if (subChoice < 1 || subChoice > subjects.size()) {
            System.out.println("[ERROR] Invalid subject selected.");
            return null;
        }
        return subjects.get(subChoice - 1);
    }

    private Teacher promptTeacher() {
        System.out.println("\nSelect Teacher:");
        List<Teacher> teachers = manager.getRegisteredTeachers();
        for (int i = 0; i < teachers.size(); i++) {
            System.out.printf(" %d. %s [%s]\n", (i + 1), teachers.get(i).getName(), teachers.get(i).getShortCode());
        }
        int teachChoice = readIntInput("Enter teacher choice (1-" + teachers.size() + "): ");
        if (teachChoice < 1 || teachChoice > teachers.size()) {
            System.out.println("[ERROR] Invalid teacher selected.");
            return null;
        }
        return teachers.get(teachChoice - 1);
    }

    private Classroom promptClassroom() {
        System.out.println("\nSelect Classroom:");
        List<Classroom> rooms = manager.getRegisteredClassrooms();
        for (int i = 0; i < rooms.size(); i++) {
            System.out.printf(" %d. Room %s (%s, Cap: %d)\n", (i + 1), rooms.get(i).getRoomNumber(),
                    rooms.get(i).getBlock(), rooms.get(i).getCapacity());
        }
        int roomChoice = readIntInput("Enter classroom choice (1-" + rooms.size() + "): ");
        if (roomChoice < 1 || roomChoice > rooms.size()) {
            System.out.println("[ERROR] Invalid classroom selected.");
            return null;
        }
        return rooms.get(roomChoice - 1);
    }

    private StudentBatch promptBatch() {
        System.out.println("\nSelect Student Batch:");
        List<StudentBatch> batches = manager.getRegisteredBatches();
        for (int i = 0; i < batches.size(); i++) {
            System.out.printf(" %d. Batch %s (Sem %d)\n", (i + 1), batches.get(i).getBatchId(), batches.get(i).getSemester());
        }
        int batchChoice = readIntInput("Enter batch choice (1-" + batches.size() + "): ");
        if (batchChoice < 1 || batchChoice > batches.size()) {
            System.out.println("[ERROR] Invalid batch selected.");
            return null;
        }
        return batches.get(batchChoice - 1);
    }

    private int readIntInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("[INPUT ERROR] Please enter a valid integer number.");
            }
        }
    }
}
