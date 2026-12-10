# Automated Timetable Conflict Detector & Scheduler (JDBC Edition)
**Course:** Programming in Java (25CSE0202)  
**Academic Milestone:** Final Evaluation — Full JDBC Relational Persistence  
**Target Context:** Chitkara University Institute of Engineering & Technology (BE CSE, 3rd Sem, Batch 2025)  
**Project Group:** G13-PID-11 (Target Cohort: Group G-13)  

---

## 1. Problem Statement
In higher education institutions, manual scheduling of lecture timetables frequently results in resource conflicts—such as faculty members being assigned to two different rooms simultaneously (**Teacher Clash**), multiple cohorts competing for the same lecture hall (**Classroom Clash**), or student groups being scheduled for two subjects at the exact same hour (**Batch Clash**).

The **Automated Timetable Conflict Detector** is an object-oriented Java application backed by **JDBC relational database persistence**. It enforces strict conflict-detection rules before persisting sessions, supports complete **CRUD** (Create, Read, Update, Delete) via `PreparedStatement`, executes parameterized SQL searches and workload aggregates, dynamically discovers available rooms/faculty, and generates formatted weekly timetable grids.

---

## 2. Key Features
1. **Full JDBC Relational Persistence (`com.timetable.db`):**
   - 6 normalized SQL tables (`teachers`, `classrooms`, `subjects`, `student_batches`, `time_slots`, `timetable_entries`) with `PRIMARY KEY`, `FOREIGN KEY`, and `UNIQUE` constraints.
   - Supports **SQLite JDBC** (zero-setup embedded DB by default) and **MySQL 8.0** via `data/db.properties` + `data/schema_mysql.sql`.
2. **Complete CRUD Operations:**
   - **Create:** Schedule new sessions with real-time clash validation + JDBC `INSERT`.
   - **Read:** View schedules by Student Batch, Teacher, Classroom, or Master list via SQL `JOIN` & `ResultSet` object mapping.
   - **Update:** Reschedule existing sessions with conflict checking + JDBC `UPDATE`.
   - **Delete:** Cancel/remove sessions via JDBC `DELETE`.
3. **Deterministic Conflict Detection Engine:**
   - **Teacher Clash Detection:** Throws `TeacherClashException` on faculty double-booking.
   - **Classroom Clash Detection:** Throws `ClassroomClashException` on room collisions.
   - **Batch Clash Detection:** Throws `BatchClashException` on student cohort overlaps.
4. **Free Time Slot & Resource Discovery:**
   - Query unoccupied classrooms, available teachers, and free student batch slots for any day/period.
5. **SQL Search & Workload Analytics:**
   - Parameterized `LIKE` search by teacher or subject, plus faculty weekly hours summary using SQL `GROUP BY` and `COUNT`.
6. **Formatted Weekly Timetable Report & Viva Demo Mode:**
   - 5×7 ASCII weekly grid matching Chitkara University's Group G-13 schedule + 1-click clash demo cases.

---

## 3. Package & Project Architecture

```
TimetableConflictDetector/
├── bin/                             # Compiled bytecode (.class files)
├── lib/                             # JDBC Drivers (sqlite-jdbc, mysql-connector-j, slf4j)
├── data/
│   ├── db.properties                # JDBC configuration (SQLite default / MySQL ready)
│   ├── schema_mysql.sql             # MySQL 8.0 relational schema script
│   └── timetable.db                 # Auto-created SQLite relational database
├── src/
│   └── com/
│       └── timetable/
│           ├── model/               # OOP Domain Entities (Person, Teacher, Classroom, Subject, StudentBatch, TimeSlot, TimetableEntry)
│           ├── exception/           # Custom Checked Exceptions (TimetableException, Teacher/Classroom/BatchClashException)
│           ├── db/
│           │   ├── DatabaseConnection.java  # DriverManager, properties loader, DatabaseMetaData
│           │   └── TimetableDAO.java        # Statement, PreparedStatement CRUD, ResultSet mapping, Transactions
│           ├── service/
│           │   ├── TimetableService.java    # Business interface contract
│           │   └── TimetableManager.java    # Conflict engine, Stream queries & JDBC orchestration
│           ├── ui/
│           │   └── MainApp.java             # Interactive CLI menu, weekly grid & viva demos
│           └── test/
│               └── TimetableVerificationTest.java # 10-case automated JDBC verification suite
├── run.bat                          # 1-click compile & launch application
├── test.bat                         # 1-click compile & run 10 JDBC tests
└── README.md
```

---

## 4. Integration of 3rd Sem Java Syllabus Concepts

| Syllabus Topic | Implementation Detail in Project |
| :--- | :--- |
| **JDBC & Database Programming** | `DatabaseConnection` (`DriverManager`, `DatabaseMetaData`) & `TimetableDAO` (`Statement`, `PreparedStatement`, `executeQuery()`, `executeUpdate()`, parameter binding, `ResultSet` cursor iteration & Java-object mapping, transactions with `commit()`/`rollback()`). |
| **Object-Oriented Programming** | Abstract class `Person` inherited by `Teacher`; `TimetableService` interface implemented by `TimetableManager`. |
| **Custom Exceptions & Hierarchy** | Checked exceptions extending `TimetableException` (`TeacherClashException`, `ClassroomClashException`, `BatchClashException`, `ValidationException`). |
| **Collections & Comparable** | `ArrayList`, `HashMap`, `HashSet`, and `TimetableEntry` implementing `Comparable<TimetableEntry>`. |
| **Stream API & Lambdas** | Stream pipelines (`filter()`, `map()`, `sorted()`, `collect()`) for free slot and classroom discovery. |
| **String Formatting** | `StringBuilder` and `System.out.printf` for formatted ASCII weekly grids and tables. |

---

## 5. How to Compile and Run

### Quick 1-Click Run (Windows)
- Double-click **`run.bat`** to launch the interactive application.
- Double-click **`test.bat`** to run the 10-test JDBC verification suite.

### Manual Terminal Commands
```powershell
cd C:\Users\Dhruv\.gemini\antigravity\scratch\TimetableConflictDetector

# Compile all sources (with JDBC drivers in lib/)
javac --release 17 -cp "lib/*" -d bin src\com\timetable\model\*.java src\com\timetable\exception\*.java src\com\timetable\db\*.java src\com\timetable\service\*.java src\com\timetable\ui\*.java src\com\timetable\test\*.java

# Run Interactive Application
java -cp "bin;lib/*" com.timetable.ui.MainApp

# Run Automated JDBC Verification Tests
java -cp "bin;lib/*" com.timetable.test.TimetableVerificationTest
```

---

## 6. Switching to MySQL 8.0 (Optional)
By default, the project uses embedded **SQLite JDBC** (`data/timetable.db`) so it runs out-of-the-box on any machine without database server setup. To connect to **MySQL Server 8.0**:
1. Open `data/db.properties`.
2. Comment out the `sqlite` lines and uncomment the `mysql` lines with your MySQL username and password.
3. Run the app—`TimetableDAO` will automatically create all tables in `timetable_db` and seed the Group G-13 schedule!
