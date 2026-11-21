package com.timetable.ui;

import com.timetable.exception.*;
import com.timetable.model.*;
import com.timetable.persistence.FileStorageManager;
import com.timetable.service.TimetableManager;

import java.io.File;
import java.util.*;

/**
 * Main application console user interface.
 * Implements interactive menu, report generation, search,
 * clash detection demos, and exception handling.
 */
public class MainApp {

    private static final String DATA_FILE_PATH = "data/timetable_data.csv";
    private final TimetableManager manager;
    private final Scanner scanner;
    private int nextEntryCounter = 300;

    public MainApp() {
        this.manager = new TimetableManager();
        this.scanner = new Scanner(System.in);
    }

    public static void main(String[] args) {
        MainApp app = new MainApp();
        app.start();
    }

    public void start() {
        System.out.println("============================================================================");
        System.out.println("   CHITKARA UNIVERSITY - CSE 3RD SEMESTER (BATCH 2025)");
        System.out.println("   PROJECT: AUTOMATED TIMETABLE CONFLICT DETECTOR & SCHEDULER");
        System.out.println("   Course Code: 25CSE0202 | Programming in Java Milestone");
        System.out.println("============================================================================");

        // Attempt initial data load from CSV
        File dataFile = new File(DATA_FILE_PATH);
        if (dataFile.exists()) {
            try {
                int count = FileStorageManager.importFromCSV(dataFile, manager, true);
                System.out.println("[INFO] Successfully loaded " + count + " sessions from " + DATA_FILE_PATH);
            } catch (Exception e) {
                System.err.println("[WARNING] Could not load initial CSV data: " + e.getMessage());
            }
        } else {
            System.out.println("[INFO] No previous data file found. Starting with empty/default catalog.");
        }

        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = readIntInput("Enter your choice (0-9): ");
            System.out.println();

            switch (choice) {
                case 1:
                    handleAddNewEntry();
                    break;
                case 2:
                    handleViewTimetables();
                    break;
                case 3:
                    handleConflictAudit();
                    break;
                case 4:
                    handleDisplayFreeSlotsAndResources();
                    break;
                case 5:
                    handleSearchSchedules();
                    break;
                case 6:
                    handleGenerateWeeklyReport();
                    break;
                case 7:
                    handleClashDemonstration();
                    break;
                case 8:
                    handleSaveToCSV();
                    break;
                case 9:
                    handleReloadFromCSV();
                    break;
                case 0:
                    System.out.println("Saving session data before exit...");
                    autoSave();
                    System.out.println("Thank you for using Automated Timetable Conflict Detector. Goodbye!");
                    running = false;
                    break;
                default:
                    System.out.println("[ERROR] Invalid menu choice. Please select between 0 and 9.");
            }
            System.out.println();
        }
    }

    private void printMainMenu() {
        System.out.println("----------------------------------------------------------------------------");
        System.out.println(" MAIN MENU");
        System.out.println("----------------------------------------------------------------------------");
        System.out.println(" 1. Create New Schedule Entry (Conflict Check Auto-Triggered)");
        System.out.println(" 2. View Timetables (by Batch / Teacher / Classroom)");
        System.out.println(" 3. Run Schedule Conflict Audit (Check for Clashes)");
        System.out.println(" 4. Display Free Slots & Available Resources (Rooms / Teachers)");
        System.out.println(" 5. Search Schedules (by Teacher or Subject)");
        System.out.println(" 6. Generate Weekly Timetable Grid Report (G-13 Master View)");
        System.out.println(" 7. Instant Viva/Evaluation Clash Demonstration (Test Cases)");
        System.out.println(" 8. Save Timetable to CSV File");
        System.out.println(" 9. Reload Timetable from CSV File");
        System.out.println(" 0. Exit System");
        System.out.println("----------------------------------------------------------------------------");
    }

    // =========================================================================
    // FEATURE 1: Add New Entry with Conflict Prevention
    // =========================================================================
    private void handleAddNewEntry() {
        System.out.println("=== CREATE NEW SCHEDULE ENTRY ===");

        System.out.println("Select Day:");
        DayOfWeek[] days = DayOfWeek.values();
        for (int i = 0; i < days.length; i++) {
            System.out.printf(" %d. %s (%s)\n", (i + 1), days[i].getFullName(), days[i].getShortName());
        }
        int dayChoice = readIntInput("Enter day number (1-5): ");
        if (dayChoice < 1 || dayChoice > days.length) {
            System.out.println("[ERROR] Invalid day selected.");
            return;
        }
        DayOfWeek selectedDay = days[dayChoice - 1];

        System.out.println("\nSelect Time Slot:");
        List<TimeSlot> slots = manager.getStandardTimeSlots();
        for (TimeSlot ts : slots) {
            System.out.printf(" %d. %s\n", ts.getSlotNumber(), ts.getTimeRange());
        }
        int slotChoice = readIntInput("Enter slot number (1-7): ");
        TimeSlot selectedSlot = manager.findTimeSlotByNumber(slotChoice);
        if (selectedSlot == null) {
            System.out.println("[ERROR] Invalid time slot selected.");
            return;
        }

        System.out.println("\nSelect Subject:");
        List<Subject> subjects = manager.getRegisteredSubjects();
        for (int i = 0; i < subjects.size(); i++) {
            System.out.printf(" %d. %s (%s)\n", (i + 1), subjects.get(i).getTitle(), subjects.get(i).getCode());
        }
        int subChoice = readIntInput("Enter subject choice (1-" + subjects.size() + "): ");
        if (subChoice < 1 || subChoice > subjects.size()) {
            System.out.println("[ERROR] Invalid subject selected.");
            return;
        }
        Subject selectedSubject = subjects.get(subChoice - 1);

        System.out.println("\nSelect Teacher:");
        List<Teacher> teachers = manager.getRegisteredTeachers();
        for (int i = 0; i < teachers.size(); i++) {
            System.out.printf(" %d. %s [%s]\n", (i + 1), teachers.get(i).getName(), teachers.get(i).getShortCode());
        }
        int teachChoice = readIntInput("Enter teacher choice (1-" + teachers.size() + "): ");
        if (teachChoice < 1 || teachChoice > teachers.size()) {
            System.out.println("[ERROR] Invalid teacher selected.");
            return;
        }
        Teacher selectedTeacher = teachers.get(teachChoice - 1);

        System.out.println("\nSelect Classroom:");
        List<Classroom> rooms = manager.getRegisteredClassrooms();
        for (int i = 0; i < rooms.size(); i++) {
            System.out.printf(" %d. Room %s (%s, Cap: %d)\n", (i + 1), rooms.get(i).getRoomNumber(),
                    rooms.get(i).getBlock(), rooms.get(i).getCapacity());
        }
        int roomChoice = readIntInput("Enter classroom choice (1-" + rooms.size() + "): ");
        if (roomChoice < 1 || roomChoice > rooms.size()) {
            System.out.println("[ERROR] Invalid classroom selected.");
            return;
        }
        Classroom selectedRoom = rooms.get(roomChoice - 1);

        System.out.println("\nSelect Student Batch:");
        List<StudentBatch> batches = manager.getRegisteredBatches();
        for (int i = 0; i < batches.size(); i++) {
            System.out.printf(" %d. Batch %s (Sem %d)\n", (i + 1), batches.get(i).getBatchId(), batches.get(i).getSemester());
        }
        int batchChoice = readIntInput("Enter batch choice (1-" + batches.size() + "): ");
        if (batchChoice < 1 || batchChoice > batches.size()) {
            System.out.println("[ERROR] Invalid batch selected.");
            return;
        }
        StudentBatch selectedBatch = batches.get(batchChoice - 1);

        String entryId = "TT-" + (++nextEntryCounter);
        TimetableEntry newEntry = new TimetableEntry(entryId, selectedDay, selectedSlot, 
                selectedSubject, selectedTeacher, selectedRoom, selectedBatch);

        // Attempt insertion inside a try-catch block to demonstrate multi-catch and custom exception handling
        try {
            manager.addEntry(newEntry);
            System.out.println("\n>>> SUCCESS: Session scheduled successfully!");
            System.out.println("    " + newEntry);
        } catch (TeacherClashException e) {
            System.out.println("\n>>> [CONFLICT DETECTED - TEACHER CLASH]");
            System.out.println("    Reason: " + e.getMessage());
            System.out.println("    Action: Request rejected. Teacher cannot be in two places at once.");
        } catch (ClassroomClashException e) {
            System.out.println("\n>>> [CONFLICT DETECTED - CLASSROOM CLASH]");
            System.out.println("    Reason: " + e.getMessage());
            System.out.println("    Action: Request rejected. Classroom is already occupied.");
        } catch (BatchClashException e) {
            System.out.println("\n>>> [CONFLICT DETECTED - BATCH CLASH]");
            System.out.println("    Reason: " + e.getMessage());
            System.out.println("    Action: Request rejected. Batch already has an active lecture.");
        } catch (ValidationException e) {
            System.out.println("\n>>> [VALIDATION ERROR]");
            System.out.println("    Reason: " + e.getMessage());
        }
    }

    // =========================================================================
    // FEATURE 2: View Timetables (Batch / Teacher / Room)
    // =========================================================================
    private void handleViewTimetables() {
        System.out.println("=== VIEW TIMETABLES ===");
        System.out.println("1. View by Student Batch (e.g., G-13)");
        System.out.println("2. View by Teacher (e.g., Dr.SKD, Dr.SS)");
        System.out.println("3. View by Classroom (e.g., TG-203)");
        System.out.println("4. View All Scheduled Sessions");
        int subChoice = readIntInput("Select view mode (1-4): ");

        List<TimetableEntry> result = new ArrayList<>();
        String headerTitle = "";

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
                        .collect(java.util.stream.Collectors.toList());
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
    // FEATURE 3: Schedule Conflict Audit
    // =========================================================================
    private void handleConflictAudit() {
        System.out.println("=== SCHEDULE CONFLICT AUDIT ENGINE ===");
        System.out.println("Scanning current schedule for double-bookings across teachers, rooms, and batches...");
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
    // FEATURE 4: Display Free Time Slots & Available Resources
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
                System.out.println("Select Day (1: Mon, 2: Tue, 3: Wed, 4: Thu, 5: Fri): ");
                int dayNum = readIntInput("Day (1-5): ");
                if (dayNum < 1 || dayNum > 5) {
                    System.out.println("[ERROR] Invalid day.");
                    return;
                }
                DayOfWeek day = DayOfWeek.values()[dayNum - 1];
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
                        System.out.printf("  [AVAILABLE] Room %-7s | %-16s | Capacity: %d\n",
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
    // FEATURE 5: Search Schedules by Teacher or Subject
    // =========================================================================
    private void handleSearchSchedules() {
        System.out.println("=== SEARCH SCHEDULES ===");
        System.out.println("1. Search by Teacher (e.g. Dr.SKD, Dr.SS, Dr.SB)");
        System.out.println("2. Search by Subject (e.g. JAVA, DBMS, CN, FEE-II)");
        int choice = readIntInput("Choose search criteria (1-2): ");

        if (choice == 1) {
            System.out.print("Enter teacher name or code: ");
            String q = scanner.nextLine().trim();
            List<TimetableEntry> matches = manager.getEntriesByTeacher(q);
            printEntriesTable("SEARCH RESULTS FOR TEACHER: " + q, matches);
        } else if (choice == 2) {
            System.out.print("Enter subject title or code: ");
            String q = scanner.nextLine().trim();
            List<TimetableEntry> matches = manager.getEntriesBySubject(q);
            printEntriesTable("SEARCH RESULTS FOR SUBJECT: " + q, matches);
        } else {
            System.out.println("[ERROR] Invalid search choice.");
        }
    }

    // =========================================================================
    // FEATURE 6: Generate Weekly Timetable Grid Report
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

        System.out.println("\n" + "=".repeat(105));
        System.out.printf("  WEEKLY TIMETABLE GRID: BATCH %s | CHITKARA UNIVERSITY\n", batchId.toUpperCase());
        System.out.println("=".repeat(105));

        // Build grid table: 5 rows (Mon-Fri) x 7 columns (Slots 1 to 7)
        Map<String, TimetableEntry> gridMap = new HashMap<>();
        for (TimetableEntry e : batchEntries) {
            String key = e.getDay().getShortName() + "-" + e.getSlot().getSlotNumber();
            gridMap.put(key, e);
        }

        // Header Row
        System.out.printf("%-5s | %-12s | %-12s | %-12s | %-12s | %-12s | %-12s | %-12s |\n",
                "DAY", "SLOT 1", "SLOT 2", "SLOT 3", "SLOT 4", "SLOT 5", "SLOT 6", "SLOT 7");
        System.out.printf("%-5s | %-12s | %-12s | %-12s | %-12s | %-12s | %-12s | %-12s |\n",
                "", "09:10-10:00", "10:00-10:50", "10:50-11:40", "11:40-12:30", "12:30-01:20", "01:20-02:10", "02:10-03:00");
        System.out.println("-".repeat(105));

        for (DayOfWeek day : DayOfWeek.values()) {
            StringBuilder row = new StringBuilder();
            row.append(String.format("%-5s | ", day.getShortName()));

            for (int slotNum = 1; slotNum <= 7; slotNum++) {
                String key = day.getShortName() + "-" + slotNum;
                TimetableEntry entry = gridMap.get(key);
                if (entry != null) {
                    // E.g. "JAVA [SKD]"
                    String cell = entry.getSubject().getTitle() + " (" + entry.getTeacher().getShortCode() + ")";
                    if (cell.length() > 12) cell = cell.substring(0, 12);
                    row.append(String.format("%-12s | ", cell));
                } else {
                    if (slotNum == 5) {
                        row.append(String.format("%-12s | ", "[ BREAK ]"));
                    } else {
                        row.append(String.format("%-12s | ", "- - -"));
                    }
                }
            }
            System.out.println(row);
        }
        System.out.println("=".repeat(105));
    }

    // =========================================================================
    // FEATURE 7: Instant Viva/Evaluation Demonstration Engine
    // =========================================================================
    private void handleClashDemonstration() {
        System.out.println("============================================================================");
        System.out.println("   INSTANT VIVA / EVALUATION DEMONSTRATION ENGINE");
        System.out.println("============================================================================");
        System.out.println("Select a predefined scenario to demonstrate conflict detection in real-time:");
        System.out.println(" 1. DEMO: Teacher Double-Booking Clash (Dr.SKD scheduled twice on Mon Slot 1)");
        System.out.println(" 2. DEMO: Classroom Double-Booking Clash (TG-203 double-booked on Tue Slot 1)");
        System.out.println(" 3. DEMO: Student Batch Clash (Batch G-13 double-booked on Wed Slot 1)");
        System.out.println(" 4. DEMO: Successful Non-Conflicting Scheduling (Batch G-15 in TG-301)");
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
                System.out.println("\n[TEST SCENARIO 4: NO CLASH / SUCCESSFUL SCHEDULING]");
                System.out.println("Context: Wednesday Slot 2 has free teachers and rooms.");
                System.out.println("Action: Assigning Dr. AK to teach DBMS to Batch G-15 in Room TG-301 at Wednesday Slot 2...");

                Teacher drAk = manager.findTeacherByShortCode("Dr.AK");
                Classroom room301 = manager.findClassroomByNumber("TG-301");
                Subject dbms = manager.findSubjectByTitleOrCode("DBMS");
                StudentBatch batch15 = manager.findBatchById("G-15");
                TimeSlot slot2 = manager.findTimeSlotByNumber(2);

                TimetableEntry validEntry = new TimetableEntry("DEMO-OK-101", DayOfWeek.WEDNESDAY, slot2, dbms, drAk, room301, batch15);

                try {
                    manager.addEntry(validEntry);
                    System.out.println(">>> SCHEDULING CONFIRMED: No conflicts found!");
                    System.out.println("    " + validEntry);
                    System.out.println(">>> RESULT: Entry safely added to schedule.");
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
    // FEATURE 8 & 9: Persistence (Save / Reload CSV)
    // =========================================================================
    private void handleSaveToCSV() {
        try {
            FileStorageManager.exportToCSV(manager.getAllEntries(), new File(DATA_FILE_PATH));
            System.out.println(">>> SUCCESS: " + manager.getAllEntries().size() + " records exported to " + DATA_FILE_PATH);
        } catch (Exception e) {
            System.err.println("[ERROR] Failed to save CSV: " + e.getMessage());
        }
    }

    private void handleReloadFromCSV() {
        try {
            int count = FileStorageManager.importFromCSV(new File(DATA_FILE_PATH), manager, true);
            System.out.println(">>> SUCCESS: Timetable reset and reloaded with " + count + " sessions from " + DATA_FILE_PATH);
        } catch (Exception e) {
            System.err.println("[ERROR] Failed to reload CSV: " + e.getMessage());
        }
    }

    private void autoSave() {
        try {
            FileStorageManager.exportToCSV(manager.getAllEntries(), new File(DATA_FILE_PATH));
        } catch (Exception ignored) {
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
        System.out.println("Select Day (1: Mon, 2: Tue, 3: Wed, 4: Thu, 5: Fri): ");
        int d = readIntInput("Day: ");
        if (d < 1 || d > 5) {
            System.out.println("[ERROR] Invalid day.");
            return null;
        }
        return DayOfWeek.values()[d - 1];
    }

    private TimeSlot promptSlot() {
        System.out.println("Select Slot (1 to 7): ");
        int s = readIntInput("Slot number: ");
        TimeSlot slot = manager.findTimeSlotByNumber(s);
        if (slot == null) {
            System.out.println("[ERROR] Invalid slot number.");
            return null;
        }
        return slot;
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
