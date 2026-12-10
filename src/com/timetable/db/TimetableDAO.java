package com.timetable.db;

import com.timetable.model.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Data Access Object (DAO) for relational timetable persistence via JDBC.
 * Demonstrates:
 * - Statement (DDL table creation)
 * - PreparedStatement (secure parameterized CRUD & SQL JOIN queries)
 * - ResultSet processing (cursor iteration, typed getters, Java-object mapping)
 * - Transactions (setAutoCommit, commit, rollback)
 * - Exception-safe resource management (try-with-resources)
 */
public class TimetableDAO {

    private final DatabaseConnection dbConnection;

    private static final String BASE_JOIN_SELECT =
            "SELECT te.entry_id, te.day_of_week, " +
            "       ts.slot_number, ts.time_range, " +
            "       s.subject_code, s.title, s.credits, s.is_lab_subject, " +
            "       t.teacher_id, t.name AS teacher_name, t.email, t.department, t.short_code, " +
            "       c.room_number, c.block, c.capacity, c.is_lab, " +
            "       b.batch_id, b.semester, b.student_count " +
            "FROM timetable_entries te " +
            "JOIN time_slots ts      ON te.slot_number  = ts.slot_number " +
            "JOIN subjects s         ON te.subject_code = s.subject_code " +
            "JOIN teachers t         ON te.teacher_id   = t.teacher_id " +
            "JOIN classrooms c       ON te.room_number  = c.room_number " +
            "JOIN student_batches b  ON te.batch_id     = b.batch_id ";

    public TimetableDAO(DatabaseConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    /**
     * Creates all relational tables (teachers, classrooms, subjects, student_batches,
     * time_slots, timetable_entries) if they do not already exist.
     */
    public void initializeDatabase() throws SQLException {
        String createTeachers =
                "CREATE TABLE IF NOT EXISTS teachers (" +
                "  teacher_id VARCHAR(20) PRIMARY KEY," +
                "  name       VARCHAR(100) NOT NULL," +
                "  email      VARCHAR(120) NOT NULL," +
                "  department VARCHAR(50) NOT NULL," +
                "  short_code VARCHAR(20) NOT NULL UNIQUE" +
                ")";

        String createClassrooms =
                "CREATE TABLE IF NOT EXISTS classrooms (" +
                "  room_number VARCHAR(20) PRIMARY KEY," +
                "  block       VARCHAR(60) NOT NULL," +
                "  capacity    INT NOT NULL," +
                "  is_lab      BOOLEAN NOT NULL DEFAULT FALSE" +
                ")";

        String createSubjects =
                "CREATE TABLE IF NOT EXISTS subjects (" +
                "  subject_code   VARCHAR(20) PRIMARY KEY," +
                "  title          VARCHAR(80) NOT NULL UNIQUE," +
                "  credits        INT NOT NULL," +
                "  is_lab_subject BOOLEAN NOT NULL DEFAULT FALSE" +
                ")";

        String createBatches =
                "CREATE TABLE IF NOT EXISTS student_batches (" +
                "  batch_id      VARCHAR(20) PRIMARY KEY," +
                "  semester      INT NOT NULL," +
                "  student_count INT NOT NULL" +
                ")";

        String createTimeSlots =
                "CREATE TABLE IF NOT EXISTS time_slots (" +
                "  slot_number INT PRIMARY KEY," +
                "  time_range  VARCHAR(30) NOT NULL" +
                ")";

        String createEntries =
                "CREATE TABLE IF NOT EXISTS timetable_entries (" +
                "  entry_id     VARCHAR(20) PRIMARY KEY," +
                "  day_of_week  VARCHAR(15) NOT NULL," +
                "  slot_number  INT NOT NULL," +
                "  subject_code VARCHAR(20) NOT NULL," +
                "  teacher_id   VARCHAR(20) NOT NULL," +
                "  room_number  VARCHAR(20) NOT NULL," +
                "  batch_id     VARCHAR(20) NOT NULL," +
                "  FOREIGN KEY (slot_number)  REFERENCES time_slots(slot_number)," +
                "  FOREIGN KEY (subject_code) REFERENCES subjects(subject_code)," +
                "  FOREIGN KEY (teacher_id)   REFERENCES teachers(teacher_id)," +
                "  FOREIGN KEY (room_number)  REFERENCES classrooms(room_number)," +
                "  FOREIGN KEY (batch_id)     REFERENCES student_batches(batch_id)," +
                "  UNIQUE (day_of_week, slot_number, teacher_id)," +
                "  UNIQUE (day_of_week, slot_number, room_number)," +
                "  UNIQUE (day_of_week, slot_number, batch_id)" +
                ")";

        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(createTeachers);
            stmt.executeUpdate(createClassrooms);
            stmt.executeUpdate(createSubjects);
            stmt.executeUpdate(createBatches);
            stmt.executeUpdate(createTimeSlots);
            stmt.executeUpdate(createEntries);
        }
    }

    /**
     * Seeds default Chitkara University catalog and G-13 / G-14 timetable entries
     * inside a JDBC transaction if the database has no entries yet.
     */
    public void seedDefaultDataIfEmpty() throws SQLException {
        if (countRows("time_slots") > 0) {
            return;
        }
        seedDefaultsTransactional(false);
    }

    /**
     * Clears timetable_entries and re-seeds the default Chitkara G-13 / G-14 schedule.
     */
    public void resetToDefaultSchedule() throws SQLException {
        seedDefaultsTransactional(true);
    }

    private void seedDefaultsTransactional(boolean clearFirst) throws SQLException {
        try (Connection conn = dbConnection.getConnection()) {
            boolean previousAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);

            try {
                if (clearFirst) {
                    try (Statement st = conn.createStatement()) {
                        st.executeUpdate("DELETE FROM timetable_entries");
                    }
                }

                // Seed Catalogs (only if missing)
                if (countRows(conn, "time_slots") == 0) {
                    insertTimeSlots(conn);
                }
                if (countRows(conn, "teachers") == 0) {
                    insertDefaultTeachers(conn);
                }
                if (countRows(conn, "classrooms") == 0) {
                    insertDefaultClassrooms(conn);
                }
                if (countRows(conn, "subjects") == 0) {
                    insertDefaultSubjects(conn);
                }
                if (countRows(conn, "student_batches") == 0) {
                    insertDefaultBatches(conn);
                }
                if (countRows(conn, "timetable_entries") == 0) {
                    insertDefaultScheduleEntries(conn);
                }

                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(previousAutoCommit);
            }
        }
    }

    private void insertTimeSlots(Connection conn) throws SQLException {
        String sql = "INSERT INTO time_slots (slot_number, time_range) VALUES (?, ?)";
        Object[][] slots = {
            {1, "09:10 - 10:00"},
            {2, "10:00 - 10:50"},
            {3, "10:50 - 11:40"},
            {4, "11:40 - 12:30"},
            {5, "12:30 - 01:20"},
            {6, "01:20 - 02:10"},
            {7, "02:10 - 03:00"}
        };
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Object[] row : slots) {
                ps.setInt(1, (Integer) row[0]);
                ps.setString(2, (String) row[1]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private void insertDefaultTeachers(Connection conn) throws SQLException {
        String sql = "INSERT INTO teachers (teacher_id, name, email, department, short_code) VALUES (?, ?, ?, ?, ?)";
        String[][] teachers = {
            {"T101", "Dr. Sanjeev Kumar", "sanjeev.k@chitkara.edu.in", "CSE", "Dr.SKD"},
            {"T102", "Dr. Sheifali Sharma", "sheifali.s@chitkara.edu.in", "CSE", "Dr.SS"},
            {"T103", "Dr. Shalu Bansal", "shalu.b@chitkara.edu.in", "CSE", "Dr.SB"},
            {"T104", "Dr. Amanpreet Kaur", "amanpreet.k@chitkara.edu.in", "CSE", "Dr.AK"},
            {"T105", "Er. Pooja Sharma", "pooja.s@chitkara.edu.in", "CSE", "Er.PS"}
        };
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (String[] t : teachers) {
                ps.setString(1, t[0]);
                ps.setString(2, t[1]);
                ps.setString(3, t[2]);
                ps.setString(4, t[3]);
                ps.setString(5, t[4]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private void insertDefaultClassrooms(Connection conn) throws SQLException {
        String sql = "INSERT INTO classrooms (room_number, block, capacity, is_lab) VALUES (?, ?, ?, ?)";
        Object[][] rooms = {
            {"TG-203", "Turing Block", 70, false},
            {"TG-204", "Turing Block", 70, false},
            {"TG-301", "Turing Block", 75, false},
            {"CL-01", "Turing Block Labs", 40, true},
            {"CL-02", "Turing Block Labs", 40, true}
        };
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Object[] r : rooms) {
                ps.setString(1, (String) r[0]);
                ps.setString(2, (String) r[1]);
                ps.setInt(3, (Integer) r[2]);
                ps.setBoolean(4, (Boolean) r[3]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private void insertDefaultSubjects(Connection conn) throws SQLException {
        String sql = "INSERT INTO subjects (subject_code, title, credits, is_lab_subject) VALUES (?, ?, ?, ?)";
        Object[][] subjects = {
            {"25CSE0202", "JAVA", 4, false},
            {"25CSE0203", "DBMS", 4, false},
            {"25CSE0204", "CN", 3, false},
            {"25CSE0205", "FEE-II", 3, false},
            {"25CSE0206", "CN Lab", 2, true}
        };
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Object[] s : subjects) {
                ps.setString(1, (String) s[0]);
                ps.setString(2, (String) s[1]);
                ps.setInt(3, (Integer) s[2]);
                ps.setBoolean(4, (Boolean) s[3]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private void insertDefaultBatches(Connection conn) throws SQLException {
        String sql = "INSERT INTO student_batches (batch_id, semester, student_count) VALUES (?, ?, ?)";
        Object[][] batches = {
            {"G-13", 3, 65},
            {"G-14", 3, 65},
            {"G-15", 3, 60}
        };
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Object[] b : batches) {
                ps.setString(1, (String) b[0]);
                ps.setInt(2, (Integer) b[1]);
                ps.setInt(3, (Integer) b[2]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private void insertDefaultScheduleEntries(Connection conn) throws SQLException {
        String sql = "INSERT INTO timetable_entries " +
                     "(entry_id, day_of_week, slot_number, subject_code, teacher_id, room_number, batch_id) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";

        // G-13 and G-14 timetable records
        Object[][] rows = {
            {"TT-101", "MONDAY", 1, "25CSE0202", "T101", "TG-203", "G-13"},
            {"TT-102", "MONDAY", 2, "25CSE0202", "T101", "TG-203", "G-13"},
            {"TT-103", "MONDAY", 3, "25CSE0204", "T103", "TG-203", "G-13"},
            {"TT-104", "MONDAY", 6, "25CSE0205", "T102", "TG-203", "G-13"},
            {"TT-105", "MONDAY", 7, "25CSE0205", "T102", "TG-203", "G-13"},

            {"TT-106", "TUESDAY", 1, "25CSE0203", "T101", "TG-203", "G-13"},
            {"TT-107", "TUESDAY", 2, "25CSE0203", "T101", "TG-203", "G-13"},
            {"TT-108", "TUESDAY", 3, "25CSE0202", "T101", "TG-203", "G-13"},
            {"TT-109", "TUESDAY", 4, "25CSE0202", "T101", "TG-203", "G-13"},
            {"TT-110", "TUESDAY", 6, "25CSE0205", "T101", "TG-203", "G-13"},
            {"TT-111", "TUESDAY", 7, "25CSE0205", "T101", "TG-203", "G-13"},

            {"TT-112", "WEDNESDAY", 1, "25CSE0204", "T103", "TG-203", "G-13"},
            {"TT-113", "WEDNESDAY", 3, "25CSE0202", "T102", "TG-203", "G-13"},
            {"TT-114", "WEDNESDAY", 4, "25CSE0202", "T102", "TG-203", "G-13"},

            {"TT-115", "THURSDAY", 1, "25CSE0206", "T103", "TG-203", "G-13"},
            {"TT-116", "THURSDAY", 2, "25CSE0206", "T103", "TG-203", "G-13"},
            {"TT-117", "THURSDAY", 3, "25CSE0202", "T102", "TG-203", "G-13"},
            {"TT-118", "THURSDAY", 4, "25CSE0202", "T102", "TG-203", "G-13"},
            {"TT-119", "THURSDAY", 6, "25CSE0205", "T101", "TG-203", "G-13"},
            {"TT-120", "THURSDAY", 7, "25CSE0205", "T101", "TG-203", "G-13"},

            {"TT-121", "FRIDAY", 3, "25CSE0202", "T101", "TG-203", "G-13"},
            {"TT-122", "FRIDAY", 4, "25CSE0202", "T101", "TG-203", "G-13"},
            {"TT-123", "FRIDAY", 6, "25CSE0203", "T101", "TG-203", "G-13"},
            {"TT-124", "FRIDAY", 7, "25CSE0203", "T101", "TG-203", "G-13"},

            // Group G-14 entries for multi-batch clash demonstration
            {"TT-201", "MONDAY", 1, "25CSE0203", "T104", "TG-204", "G-14"},
            {"TT-202", "MONDAY", 2, "25CSE0203", "T104", "TG-204", "G-14"},
            {"TT-203", "WEDNESDAY", 2, "25CSE0202", "T104", "TG-204", "G-14"},
            {"TT-204", "FRIDAY", 1, "25CSE0204", "T103", "TG-204", "G-14"},
            {"TT-205", "FRIDAY", 2, "25CSE0204", "T103", "TG-204", "G-14"}
        };

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Object[] r : rows) {
                ps.setString(1, (String) r[0]);
                ps.setString(2, (String) r[1]);
                ps.setInt(3, (Integer) r[2]);
                ps.setString(4, (String) r[3]);
                ps.setString(5, (String) r[4]);
                ps.setString(6, (String) r[5]);
                ps.setString(7, (String) r[6]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    // =========================================================================
    // CRUD OPERATIONS (Create, Read, Update, Delete) via PreparedStatement
    // =========================================================================

    /**
     * CREATE: Inserts a new TimetableEntry into the relational database.
     */
    public void insertEntry(TimetableEntry entry) throws SQLException {
        String sql = "INSERT INTO timetable_entries " +
                     "(entry_id, day_of_week, slot_number, subject_code, teacher_id, room_number, batch_id) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, entry.getEntryId());
            ps.setString(2, entry.getDay().name());
            ps.setInt(3, entry.getSlot().getSlotNumber());
            ps.setString(4, entry.getSubject().getCode());
            ps.setString(5, entry.getTeacher().getId());
            ps.setString(6, entry.getClassroom().getRoomNumber());
            ps.setString(7, entry.getBatch().getBatchId());
            ps.executeUpdate();
        }
    }

    /**
     * READ: Loads all timetable entries using a multi-table SQL JOIN and ResultSet mapping.
     */
    public List<TimetableEntry> getAllEntries() throws SQLException {
        List<TimetableEntry> list = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(BASE_JOIN_SELECT);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSetToEntry(rs));
            }
        }
        return list;
    }

    /**
     * READ (Parameterized): Fetches a single TimetableEntry by its Entry ID.
     */
    public TimetableEntry findByEntryId(String entryId) throws SQLException {
        String sql = BASE_JOIN_SELECT + "WHERE UPPER(te.entry_id) = UPPER(?)";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, entryId.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToEntry(rs);
                }
            }
        }
        return null;
    }

    /**
     * READ (Parameterized LIKE Search): Searches schedule entries by teacher name or code in SQL.
     */
    public List<TimetableEntry> searchByTeacher(String query) throws SQLException {
        String sql = BASE_JOIN_SELECT +
                     "WHERE LOWER(t.name) LIKE ? OR LOWER(t.short_code) LIKE ? OR UPPER(t.teacher_id) = UPPER(?)";
        String pattern = "%" + query.trim().toLowerCase() + "%";
        List<TimetableEntry> list = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, query.trim());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToEntry(rs));
                }
            }
        }
        return list;
    }

    /**
     * READ (Parameterized LIKE Search): Searches schedule entries by subject title or code in SQL.
     */
    public List<TimetableEntry> searchBySubject(String query) throws SQLException {
        String sql = BASE_JOIN_SELECT +
                     "WHERE LOWER(s.title) LIKE ? OR LOWER(s.subject_code) LIKE ?";
        String pattern = "%" + query.trim().toLowerCase() + "%";
        List<TimetableEntry> list = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToEntry(rs));
                }
            }
        }
        return list;
    }

    /**
     * UPDATE: Updates an existing timetable entry in the database.
     */
    public boolean updateEntry(TimetableEntry entry) throws SQLException {
        String sql = "UPDATE timetable_entries SET " +
                     "day_of_week = ?, slot_number = ?, subject_code = ?, " +
                     "teacher_id = ?, room_number = ?, batch_id = ? " +
                     "WHERE UPPER(entry_id) = UPPER(?)";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, entry.getDay().name());
            ps.setInt(2, entry.getSlot().getSlotNumber());
            ps.setString(3, entry.getSubject().getCode());
            ps.setString(4, entry.getTeacher().getId());
            ps.setString(5, entry.getClassroom().getRoomNumber());
            ps.setString(6, entry.getBatch().getBatchId());
            ps.setString(7, entry.getEntryId());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * DELETE: Removes a timetable entry from the database by Entry ID.
     */
    public boolean deleteEntry(String entryId) throws SQLException {
        String sql = "DELETE FROM timetable_entries WHERE UPPER(entry_id) = UPPER(?)";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, entryId.trim());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * SQL Aggregate Query: Returns weekly lecture hours per teacher using GROUP BY and COUNT.
     */
    public Map<String, Integer> getTeacherWorkloadHours() throws SQLException {
        String sql = "SELECT t.short_code, t.name, COUNT(te.entry_id) AS total_hours " +
                     "FROM teachers t " +
                     "LEFT JOIN timetable_entries te ON t.teacher_id = te.teacher_id " +
                     "GROUP BY t.teacher_id, t.short_code, t.name " +
                     "ORDER BY total_hours DESC, t.short_code ASC";
        Map<String, Integer> workload = new LinkedHashMap<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String label = rs.getString("short_code") + " (" + rs.getString("name") + ")";
                workload.put(label, rs.getInt("total_hours"));
            }
        }
        return workload;
    }

    // =========================================================================
    // CATALOG LOADERS (ResultSet -> Java Model Mapping)
    // =========================================================================

    public List<Teacher> getAllTeachers() throws SQLException {
        String sql = "SELECT teacher_id, name, email, department, short_code FROM teachers ORDER BY teacher_id";
        List<Teacher> list = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Teacher(
                        rs.getString("teacher_id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("department"),
                        rs.getString("short_code")
                ));
            }
        }
        return list;
    }

    public List<Classroom> getAllClassrooms() throws SQLException {
        String sql = "SELECT room_number, block, capacity, is_lab FROM classrooms ORDER BY room_number";
        List<Classroom> list = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Classroom(
                        rs.getString("room_number"),
                        rs.getString("block"),
                        rs.getInt("capacity"),
                        rs.getBoolean("is_lab")
                ));
            }
        }
        return list;
    }

    public List<Subject> getAllSubjects() throws SQLException {
        String sql = "SELECT subject_code, title, credits, is_lab_subject FROM subjects ORDER BY subject_code";
        List<Subject> list = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Subject(
                        rs.getString("subject_code"),
                        rs.getString("title"),
                        rs.getInt("credits"),
                        rs.getBoolean("is_lab_subject")
                ));
            }
        }
        return list;
    }

    public List<StudentBatch> getAllBatches() throws SQLException {
        String sql = "SELECT batch_id, semester, student_count FROM student_batches ORDER BY batch_id";
        List<StudentBatch> list = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new StudentBatch(
                        rs.getString("batch_id"),
                        rs.getInt("semester"),
                        rs.getInt("student_count")
                ));
            }
        }
        return list;
    }

    public List<TimeSlot> getAllTimeSlots() throws SQLException {
        String sql = "SELECT slot_number, time_range FROM time_slots ORDER BY slot_number";
        List<TimeSlot> list = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new TimeSlot(
                        rs.getInt("slot_number"),
                        rs.getString("time_range")
                ));
            }
        }
        return list;
    }

    public int countRows(String tableName) throws SQLException {
        try (Connection conn = dbConnection.getConnection()) {
            return countRows(conn, tableName);
        }
    }

    private int countRows(Connection conn, String tableName) throws SQLException {
        String sql = "SELECT COUNT(*) FROM " + tableName;
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    /**
     * Maps a JDBC ResultSet row (from BASE_JOIN_SELECT) into a complete TimetableEntry object.
     */
    private TimetableEntry mapResultSetToEntry(ResultSet rs) throws SQLException {
        String entryId = rs.getString("entry_id");
        DayOfWeek day = DayOfWeek.fromString(rs.getString("day_of_week"));

        TimeSlot slot = new TimeSlot(
                rs.getInt("slot_number"),
                rs.getString("time_range")
        );

        Subject subject = new Subject(
                rs.getString("subject_code"),
                rs.getString("title"),
                rs.getInt("credits"),
                rs.getBoolean("is_lab_subject")
        );

        Teacher teacher = new Teacher(
                rs.getString("teacher_id"),
                rs.getString("teacher_name"),
                rs.getString("email"),
                rs.getString("department"),
                rs.getString("short_code")
        );

        Classroom classroom = new Classroom(
                rs.getString("room_number"),
                rs.getString("block"),
                rs.getInt("capacity"),
                rs.getBoolean("is_lab")
        );

        StudentBatch batch = new StudentBatch(
                rs.getString("batch_id"),
                rs.getInt("semester"),
                rs.getInt("student_count")
        );

        return new TimetableEntry(entryId, day, slot, subject, teacher, classroom, batch);
    }
}
