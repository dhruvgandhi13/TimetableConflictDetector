@echo off
title Automated Timetable Conflict Detector - Group G-13
cd /d "%~dp0"

echo ============================================================================
echo   CHITKARA UNIVERSITY - BE CSE 3RD SEMESTER
echo   AUTOMATED TIMETABLE CONFLICT DETECTOR
echo ============================================================================
echo.

REM Recompile with broad Java version compatibility (Java 17+)
if not exist "bin" mkdir bin
javac --release 17 -d bin src\com\timetable\model\*.java src\com\timetable\exception\*.java src\com\timetable\service\*.java src\com\timetable\persistence\*.java src\com\timetable\ui\*.java src\com\timetable\test\*.java 2>nul
if errorlevel 1 (
    REM Fallback to standard javac if --release 17 is not supported by older compiler
    javac -d bin src\com\timetable\model\*.java src\com\timetable\exception\*.java src\com\timetable\service\*.java src\com\timetable\persistence\*.java src\com\timetable\ui\*.java src\com\timetable\test\*.java
)

echo Starting application...
echo.
java -cp bin com.timetable.ui.MainApp

pause
