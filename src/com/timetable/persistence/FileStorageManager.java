package com.timetable.persistence;

import com.timetable.exception.TimetableException;
import com.timetable.exception.ValidationException;
import com.timetable.model.*;
import com.timetable.service.TimetableManager;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles text/CSV file persistence for Timetable entries.
 * Demonstrates:
 * - Character Streams (BufferedReader, BufferedWriter, FileReader, FileWriter)
 * - Exception-safe resource management via try-with-resources
 * - CSV collection import, export, and record validation.
 */
public class FileStorageManager {

    private static final String CSV_HEADER = "EntryId,Day,SlotNumber,SubjectTitle,TeacherCode,RoomNumber,BatchId";

    /**
     * Exports a list of timetable entries to a CSV file.
     */
    public static void exportToCSV(List<TimetableEntry> entries, File file) throws IOException {
        if (file.getParentFile() != null && !file.getParentFile().exists()) {
            file.getParentFile().mkdirs();
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write(CSV_HEADER);
            writer.newLine();

            for (TimetableEntry entry : entries) {
                String line = String.format("%s,%s,%d,%s,%s,%s,%s",
                        entry.getEntryId(),
                        entry.getDay().name(),
                        entry.getSlot().getSlotNumber(),
                        entry.getSubject().getTitle(),
                        entry.getTeacher().getShortCode(),
                        entry.getClassroom().getRoomNumber(),
                        entry.getBatch().getBatchId());
                writer.write(line);
                writer.newLine();
            }
        }
    }

    /**
     * Imports timetable entries from a CSV file into the TimetableManager.
     * Skips headers and validates each record.
     */
    public static int importFromCSV(File file, TimetableManager manager, boolean clearExisting) 
            throws IOException, TimetableException {
        if (!file.exists()) {
            throw new FileNotFoundException("Timetable file not found at: " + file.getAbsolutePath());
        }

        if (clearExisting) {
            manager.clearAll();
        }

        int importedCount = 0;
        List<String> failedRecords = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine(); // Read header
            int lineNumber = 1;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue; // Skip comments and empty lines
                }

                String[] tokens = line.split(",");
                if (tokens.length < 7) {
                    failedRecords.add("Line " + lineNumber + ": Insufficient columns -> " + line);
                    continue;
                }

                String entryId = tokens[0].trim();
                DayOfWeek day = DayOfWeek.fromString(tokens[1].trim());
                int slotNumber;
                try {
                    slotNumber = Integer.parseInt(tokens[2].trim());
                } catch (NumberFormatException nfe) {
                    failedRecords.add("Line " + lineNumber + ": Invalid slot number -> " + tokens[2]);
                    continue;
                }

                String subjectQuery = tokens[3].trim();
                String teacherCode = tokens[4].trim();
                String roomNumber = tokens[5].trim();
                String batchId = tokens[6].trim();

                // Lookup referenced objects from manager catalog
                TimeSlot slot = manager.findTimeSlotByNumber(slotNumber);
                Subject subject = manager.findSubjectByTitleOrCode(subjectQuery);
                Teacher teacher = manager.findTeacherByShortCode(teacherCode);
                Classroom classroom = manager.findClassroomByNumber(roomNumber);
                StudentBatch batch = manager.findBatchById(batchId);

                // Auto-register batch or room or subject if not found in default catalog
                if (batch == null) {
                    batch = new StudentBatch(batchId, 3, 60);
                    manager.getRegisteredBatches().add(batch);
                }
                if (classroom == null) {
                    classroom = new Classroom(roomNumber, "Academic Block", 60, false);
                    manager.getRegisteredClassrooms().add(classroom);
                }
                if (subject == null) {
                    subject = new Subject("SUB-" + subjectQuery, subjectQuery, 3, false);
                    manager.getRegisteredSubjects().add(subject);
                }
                if (teacher == null) {
                    teacher = new Teacher("T-" + teacherCode, teacherCode, teacherCode.toLowerCase() + "@chitkara.edu.in", "CSE", teacherCode);
                    manager.getRegisteredTeachers().add(teacher);
                }

                if (day == null || slot == null) {
                    failedRecords.add("Line " + lineNumber + ": Invalid Day or Slot -> " + line);
                    continue;
                }

                TimetableEntry entry = new TimetableEntry(entryId, day, slot, subject, teacher, classroom, batch);
                // Attempt adding - will detect any conflict and throw exception
                manager.addEntry(entry);
                importedCount++;
            }
        }

        if (!failedRecords.isEmpty()) {
            System.err.println("[WARNING] Some CSV rows could not be parsed:\n" + String.join("\n", failedRecords));
        }

        return importedCount;
    }
}
