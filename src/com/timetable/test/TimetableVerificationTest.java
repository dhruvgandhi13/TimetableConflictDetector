package com.timetable.test;

import com.timetable.db.DatabaseConnection;
import com.timetable.exception.*;
import com.timetable.model.*;
import com.timetable.service.TimetableManager;

import java.io.File;
import java.util.List;
import java.util.Map;

/**
 * Automated Verification Test Suite for JDBC-backed Timetable Conflict Detector.
 * Uses an isolated SQLite test database (data/test_timetable.db) to test
 * schema creation, CRUD persistence, SQL searches, conflict detection, and aggregates.
 */
public class TimetableVerificationTest {

    private static int testsPassed = 0;
    private static int totalTests = 0;

    public static void main(String[] args) {
        System.out.println("============================================================================");
        System.out.println("   TIMETABLE CONFLICT DETECTOR - JDBC VERIFICATION TEST RUNNER");
        System.out.println("============================================================================");

        File testDbFile = new File("data/test_timetable.db");
        if (testDbFile.exists()) {
            testDbFile.delete();
        }

        try {
            DatabaseConnection testConn = new DatabaseConnection("sqlite", "jdbc:sqlite:data/test_timetable.db", "", "");
            TimetableManager manager = new TimetableManager(testConn);

            // Test 1: JDBC Schema Initialization & Seed Data
            runTest("Test 1: JDBC Schema Initialization & Default G-13/G-14 Seed", () -> {
                List<TimetableEntry> all = manager.getAllEntries();
                assertTrue(all.size() >= 29, "Expected at least 29 seeded DB rows, got: " + all.size());
                assertTrue(manager.getDao().countRows("teachers") == 5, "Expected 5 teachers in DB");
            });

            // Test 2: Teacher Clash Detection
            runTest("Test 2: Teacher Clash Detection (Dr. SKD double-booked Mon Slot 1)", () -> {
                Teacher drSkd = manager.findTeacherByShortCode("Dr.SKD");
                Classroom room204 = manager.findClassroomByNumber("TG-204");
                Subject dbms = manager.findSubjectByTitleOrCode("DBMS");
                StudentBatch batch14 = manager.findBatchById("G-14");
                TimeSlot slot1 = manager.findTimeSlotByNumber(1);

                TimetableEntry conflict = new TimetableEntry("T-CLASH", DayOfWeek.MONDAY, slot1, dbms, drSkd, room204, batch14);
                try {
                    manager.addEntry(conflict);
                    throw new AssertionError("FAILED: Expected TeacherClashException was NOT thrown!");
                } catch (TeacherClashException tce) {
                    assertTrue(tce.getMessage().contains("TEACHER CLASH"), "Exception should mention TEACHER CLASH");
                }
            });

            // Test 3: Classroom Clash Detection
            runTest("Test 3: Classroom Clash Detection (Room TG-203 occupied Tue Slot 1)", () -> {
                Teacher drAk = manager.findTeacherByShortCode("Dr.AK");
                Classroom room203 = manager.findClassroomByNumber("TG-203");
                Subject javaSub = manager.findSubjectByTitleOrCode("JAVA");
                StudentBatch batch14 = manager.findBatchById("G-14");
                TimeSlot slot1 = manager.findTimeSlotByNumber(1);

                TimetableEntry conflict = new TimetableEntry("R-CLASH", DayOfWeek.TUESDAY, slot1, javaSub, drAk, room203, batch14);
                try {
                    manager.addEntry(conflict);
                    throw new AssertionError("FAILED: Expected ClassroomClashException was NOT thrown!");
                } catch (ClassroomClashException cce) {
                    assertTrue(cce.getMessage().contains("CLASSROOM CLASH"), "Exception should mention CLASSROOM CLASH");
                }
            });

            // Test 4: Student Batch Clash Detection
            runTest("Test 4: Batch Clash Detection (Batch G-13 overlap Wed Slot 1)", () -> {
                Teacher drSs = manager.findTeacherByShortCode("Dr.SS");
                Classroom room204 = manager.findClassroomByNumber("TG-204");
                Subject feeSub = manager.findSubjectByTitleOrCode("FEE-II");
                StudentBatch batch13 = manager.findBatchById("G-13");
                TimeSlot slot1 = manager.findTimeSlotByNumber(1);

                TimetableEntry conflict = new TimetableEntry("B-CLASH", DayOfWeek.WEDNESDAY, slot1, feeSub, drSs, room204, batch13);
                try {
                    manager.addEntry(conflict);
                    throw new AssertionError("FAILED: Expected BatchClashException was NOT thrown!");
                } catch (BatchClashException bce) {
                    assertTrue(bce.getMessage().contains("BATCH CLASH"), "Exception should mention BATCH CLASH");
                }
            });

            // Test 5: JDBC CREATE + Persistent Reload Across Instances
            runTest("Test 5: JDBC CREATE & Persistence Across New Connection", () -> {
                Teacher erPs = manager.findTeacherByShortCode("Er.PS");
                Classroom room301 = manager.findClassroomByNumber("TG-301");
                Subject dbms = manager.findSubjectByTitleOrCode("DBMS");
                StudentBatch batch15 = manager.findBatchById("G-15");
                TimeSlot slot5 = manager.findTimeSlotByNumber(5);

                TimetableEntry valid = new TimetableEntry("TT-901", DayOfWeek.WEDNESDAY, slot5, dbms, erPs, room301, batch15);
                int beforeCount = manager.getAllEntries().size();
                manager.addEntry(valid);
                assertTrue(manager.getAllEntries().size() == beforeCount + 1, "In-memory count should increment");

                // Re-open fresh TimetableManager pointing to same SQLite file to verify JDBC persistence
                TimetableManager freshManager = new TimetableManager(testConn);
                TimetableEntry reloaded = freshManager.findEntryById("TT-901");
                assertTrue(reloaded != null, "Inserted entry TT-901 must persist in database");
                assertTrue("Er.PS".equalsIgnoreCase(reloaded.getTeacher().getShortCode()), "Teacher must match");
            });

            // Test 6: JDBC UPDATE (Reschedule) + Conflict Check
            runTest("Test 6: JDBC UPDATE (Reschedule TT-901 to Thursday Slot 5)", () -> {
                TimetableEntry existing = manager.findEntryById("TT-901");
                assertTrue(existing != null, "TT-901 must exist before update");
                TimeSlot slot5 = manager.findTimeSlotByNumber(5);

                TimetableEntry rescheduled = new TimetableEntry(
                        existing.getEntryId(),
                        DayOfWeek.THURSDAY,
                        slot5,
                        existing.getSubject(),
                        existing.getTeacher(),
                        existing.getClassroom(),
                        existing.getBatch()
                );
                boolean ok = manager.updateEntry(rescheduled);
                assertTrue(ok, "updateEntry should return true");

                TimetableEntry fromDb = manager.getDao().findByEntryId("TT-901");
                assertTrue(fromDb != null && fromDb.getDay() == DayOfWeek.THURSDAY, "Day in DB should update to THURSDAY");
            });

            // Test 7: JDBC DELETE
            runTest("Test 7: JDBC DELETE (Remove TT-901 from DB)", () -> {
                boolean deleted = manager.removeEntry("TT-901");
                assertTrue(deleted, "removeEntry should return true");
                assertTrue(manager.findEntryById("TT-901") == null, "TT-901 should be removed from memory");
                assertTrue(manager.getDao().findByEntryId("TT-901") == null, "TT-901 should be removed from DB");
            });

            // Test 8: SQL Parameterized Search (Teacher & Subject)
            runTest("Test 8: JDBC SQL Search by Teacher (Dr.SKD) & Subject (JAVA)", () -> {
                List<TimetableEntry> byTeacher = manager.getEntriesByTeacher("Dr.SKD");
                assertTrue(!byTeacher.isEmpty(), "Expected results for Dr.SKD");
                for (TimetableEntry e : byTeacher) {
                    assertTrue("Dr.SKD".equalsIgnoreCase(e.getTeacher().getShortCode()), "Must match Dr.SKD");
                }

                List<TimetableEntry> bySubject = manager.getEntriesBySubject("JAVA");
                assertTrue(!bySubject.isEmpty(), "Expected results for JAVA");
                for (TimetableEntry e : bySubject) {
                    assertTrue("JAVA".equalsIgnoreCase(e.getSubject().getTitle()), "Must match JAVA");
                }
            });

            // Test 9: Free Slots & Free Classrooms Query
            runTest("Test 9: Free Slots & Free Classroom Discovery", () -> {
                List<TimeSlot> freeSlots = manager.getFreeSlotsForBatch("G-13", DayOfWeek.WEDNESDAY);
                assertTrue(freeSlots.stream().anyMatch(s -> s.getSlotNumber() == 2), "Slot 2 must be free for G-13 on Wed");

                TimeSlot slot1 = manager.findTimeSlotByNumber(1);
                List<Classroom> freeRooms = manager.getFreeClassrooms(DayOfWeek.MONDAY, slot1);
                assertTrue(freeRooms.stream().anyMatch(r -> r.getRoomNumber().equalsIgnoreCase("TG-301")),
                        "TG-301 should be free on Mon Slot 1");
            });

            // Test 10: SQL Aggregate Workload Query
            runTest("Test 10: SQL GROUP BY Teacher Workload Query", () -> {
                Map<String, Integer> workload = manager.getTeacherWorkloadHours();
                assertTrue(workload.size() == 5, "Workload summary should include all 5 teachers");
                boolean skdHasHours = workload.entrySet().stream()
                        .anyMatch(e -> e.getKey().startsWith("Dr.SKD") && e.getValue() > 0);
                assertTrue(skdHasHours, "Dr.SKD should have > 0 scheduled weekly hours");
            });

        } catch (Exception e) {
            System.err.println("[FATAL TEST SETUP ERROR] " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (testDbFile.exists()) {
                testDbFile.delete();
            }
        }

        System.out.println("\n" + "=".repeat(76));
        System.out.printf("  VERIFICATION RESULT: %d / %d TESTS PASSED (%.1f%% SUCCESS RATE)\n",
                testsPassed, totalTests, totalTests > 0 ? ((double) testsPassed / totalTests) * 100 : 0.0);
        System.out.println("=".repeat(76));
        if (testsPassed != totalTests) {
            System.exit(1);
        }
    }

    private static void runTest(String testName, TestCase testCase) {
        totalTests++;
        try {
            testCase.execute();
            System.out.printf(" [PASS] %s\n", testName);
            testsPassed++;
        } catch (Throwable t) {
            System.err.printf(" [FAIL] %s -> %s\n", testName, t.getMessage());
        }
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    @FunctionalInterface
    interface TestCase {
        void execute() throws Exception;
    }
}
