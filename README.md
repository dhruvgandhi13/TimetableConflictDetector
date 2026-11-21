# Automated Timetable Conflict Detector & Scheduler
**Course:** Programming in Java (25CSE0202)  
**Academic Milestone:** Continuous Evaluation 3 - Project Milestone  
**Target Context:** Chitkara University Institute of Engineering & Technology (BE CSE, 3rd Sem, Batch 2025)  
**Student Batch:** Group G-13  

---

## 1. Problem Statement
In higher education institutions, manual scheduling of lecture timetables frequently results in resource conflicts—such as faculty members being assigned to two different rooms simultaneously (**Teacher Clash**), multiple cohorts competing for the same lecture hall (**Classroom Clash**), or student groups being scheduled for two subjects at the exact same hour (**Batch Clash**). 

The **Automated Timetable Conflict Detector** is an object-oriented Java system that enforces strict validation rules during course scheduling, audits existing schedules for collisions, dynamically reports available resources (free classrooms and faculty), and generates formatted weekly timetable grids.

---

## 2. Key Features
1. **Interactive Timetable Creation & Editing:** Schedule sessions connecting Day, Period Slot, Subject, Teacher, Classroom, and Student Batch.
2. **Deterministic Conflict Detection Engine:**
   - **Teacher Clash Detection:** Instantly throws `TeacherClashException` if a faculty member is assigned to multiple classes simultaneously.
   - **Classroom Clash Detection:** Throws `ClassroomClashException` if a lecture hall/lab is double-booked.
   - **Batch Clash Detection:** Throws `BatchClashException` if a student cohort has overlapping lectures.
3. **Free Time Slot & Resource Discovery:**
   - Identify unoccupied classrooms for any day and time slot.
   - List available (non-teaching) teachers for any slot.
   - Display free hours in a student batch's weekly schedule.
4. **Search Functionality:** Filter scheduled sessions by faculty code/name or subject title/code.
5. **Formatted Weekly Timetable Report:** ASCII grid visualization matching Chitkara University's official 7-slot schedule format.
6. **File Persistence:** Complete import/export functionality using CSV character streams (`BufferedReader`, `BufferedWriter`, try-with-resources).
7. **Instant Viva / Evaluation Demonstration Mode:** Pre-configured scenarios to demonstrate all 3 clash cases and 1 successful allocation in 5 seconds.

---

## 3. Package & Project Architecture

```
TimetableConflictDetector/
├── bin/                             # Compiled bytecode (.class files)
├── data/
│   └── timetable_data.csv           # Persistent schedule data (Pre-loaded with G-13)
├── src/
│   └── com/
│       └── timetable/
│           ├── model/
│           │   ├── DayOfWeek.java           # Working days enum (Mo, Tu, We, Th, Fr)
│           │   ├── TimeSlot.java            # Discrete periods 1 to 7
│           │   ├── Person.java              # Abstract base class (Abstraction/Inheritance)
│           │   ├── Teacher.java             # Faculty member entity (extends Person)
│           │   ├── StudentBatch.java        # Cohort entity (e.g., G-13, G-14)
│           │   ├── Classroom.java           # Room/Lab entity (capacity, block)
│           │   ├── Subject.java             # Course details (credits, code, title)
│           │   └── TimetableEntry.java      # Session model (implements Comparable)
│           ├── exception/
│           │   ├── TimetableException.java         # Base custom checked exception
│           │   ├── TeacherClashException.java      # Custom teacher collision exception
│           │   ├── ClassroomClashException.java    # Custom room collision exception
│           │   ├── BatchClashException.java        # Custom student clash exception
│           │   └── ValidationException.java        # Input parameter validation exception
│           ├── service/
│           │   ├── TimetableService.java    # Interface defining business operations
│           │   └── TimetableManager.java    # Core conflict detection and search engine
│           ├── persistence/
│           │   └── FileStorageManager.java  # CSV file I/O with try-with-resources
│           ├── ui/
│           │   └── MainApp.java             # Console menu, tables, and interaction
│           └── test/
│               └── TimetableVerificationTest.java # Automated test runner (9 test cases)
└── README.md
```

---

## 4. Integration of 3rd Sem Java Syllabus Concepts

| Syllabus Topic | Implementation Detail in Project |
| :--- | :--- |
| **Object-Oriented Programming** | Abstract class `Person` inherited by `Teacher`; `TimetableService` interface implemented by `TimetableManager`. |
| **Encapsulation & Constructors** | Private attributes, public accessors, parameterized constructors, and `this` reference across all model classes. |
| **Custom Exceptions & Hierarchy** | Checked exceptions extending `TimetableException` (`TeacherClashException`, `ClassroomClashException`, `BatchClashException`). Handled via multi-catch in `MainApp`. |
| **Collections Framework** | `ArrayList` for sequence storage, `HashMap` for weekly grid cell indexing, `Set` for occupied lookup. |
| **Sorting & Comparable** | `TimetableEntry` implements `Comparable<TimetableEntry>` for natural ordering by Day, Slot, and Batch. |
| **File I/O & Character Streams** | `BufferedReader`, `BufferedWriter`, `FileReader`, and `FileWriter` using exception-safe `try-with-resources`. |
| **Stream API & Lambdas** | Stream pipelines (`filter()`, `map()`, `sorted()`, `collect()`) used for searching teachers, subjects, and vacant classrooms. |
| **String Formatting** | `StringBuilder` and `System.out.printf` for formatted ASCII weekly grids and table reports. |

---

## 5. How to Compile and Run

### Prerequisites
* Java Development Kit (JDK 8 or higher; tested on JDK 21 / 26)
* Terminal / Command Prompt / PowerShell

### Step 1: Open Terminal in Project Root
```bash
cd C:\Users\Dhruv\.gemini\antigravity\scratch\TimetableConflictDetector
```

### Step 2: Compile All Sources
```powershell
javac -d bin (Get-ChildItem -Path src -Filter *.java -Recurse | Select-Object -ExpandProperty FullName)
```
*(Or on standard CMD:)*
```cmd
javac -d bin src\com\timetable\model\*.java src\com\timetable\exception\*.java src\com\timetable\service\*.java src\com\timetable\persistence\*.java src\com\timetable\ui\*.java src\com\timetable\test\*.java
```

### Step 3: Run the Interactive Application
```bash
java -cp bin com.timetable.ui.MainApp
```

### Step 4: Run the Automated Verification Test Suite
```bash
java -cp bin com.timetable.test.TimetableVerificationTest
```

---

## 6. Pre-loaded Sample Data (Chitkara Group G-13)
The application loads actual 3rd-Semester schedule data for **Group G-13** from `data/timetable_data.csv`:
- **JAVA (25CSE0202):** Dr. SKD / Dr. SS in Room TG-203
- **DBMS (25CSE0203):** Dr. SKD in Room TG-203
- **CN (25CSE0204):** Dr. SB in Room TG-203
- **CN Lab (25CSE0206):** Dr. SB in Room TG-203 (Double Slot: Thu Slot 1 & 2)
- **FEE-II (25CSE0205):** Dr. SKD / Dr. SS in Room TG-203
- **Group G-14:** Pre-configured in Room TG-204 for clash and multi-group demonstration.
