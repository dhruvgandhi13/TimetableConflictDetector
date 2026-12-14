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
   - Java uses MySQL Connector/J 8.4 with MySQL Server 8.0. The console prompts for the password.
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
│   ├── db.properties                # JDBC configuration (MySQL connection settings)
│   ├── schema_mysql.sql             # MySQL 8.0 relational schema script
│   └── view_timetable.sql           # Workbench query with names and times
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


## 5. Run the timetable with MySQL

1. Install JDK 17 or later and start MySQL Server 8.0. The project includes Connector/J.
2. On a new installation, open [the schema](data/schema_mysql.sql) in MySQL Workbench and execute it once. Skip this step if your timetable_db already exists.
3. Match the host, port and username in data/db.properties to your Workbench connection. The account needs CREATE and read/write access to the timetable schema. Keep passwords out of the file.
4. From the project folder, run run.bat in a Windows terminal. Enter the MySQL password at the hidden prompt. Java loads the demo schedule when the time_slots table is empty.
5. Choose 10 to check the database connection and 0 to return. The reset option replaces the schedule.

## 6. Verify a reschedule in Workbench

Use menu option 3 to move a session to a free slot. Run this query again with Ctrl+Enter after each change.

~~~sql
SELECT * FROM timetable_db.timetable_entries WHERE entry_id = 'TT-101';
~~~

In the JDBC test, TT-101 moved from Monday slot 1 to slot 4. Workbench showed the change and then showed slot 1 again after restoration. The screenshots show the query and the restored schedule.

![MySQL Workbench query and tables](docs/workbench-0.jpg)

![Restored timetable with TT-101 in Monday slot 1](docs/workbench-1.jpg)

Run [the full schedule query](data/view_timetable.sql) to display teacher names and lecture times. Make edits in Java so conflict checks run. Restart Java after external changes.

## 7. Automated tests

Run test.bat for the ten isolated JDBC checks. The test runner alone uses SQLite so it can reset its temporary data without changing the MySQL timetable. The interactive application requires MySQL.
