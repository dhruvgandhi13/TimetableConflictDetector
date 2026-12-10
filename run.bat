@echo off
title Automated Timetable Conflict Detector (JDBC) - Group G-13
cd /d "%~dp0"

echo ============================================================================
echo   CHITKARA UNIVERSITY - BE CSE 3RD SEMESTER
echo   AUTOMATED TIMETABLE CONFLICT DETECTOR (JDBC EDITION)
echo ============================================================================
echo.

if not exist "bin" mkdir bin
javac --release 17 -cp "lib/*" -d bin src\com\timetable\model\*.java src\com\timetable\exception\*.java src\com\timetable\db\*.java src\com\timetable\service\*.java src\com\timetable\ui\*.java src\com\timetable\test\*.java 2>nul
if errorlevel 1 (
    javac -cp "lib/*" -d bin src\com\timetable\model\*.java src\com\timetable\exception\*.java src\com\timetable\db\*.java src\com\timetable\service\*.java src\com\timetable\ui\*.java src\com\timetable\test\*.java
)

if errorlevel 1 (
    echo [ERROR] Compilation failed. Ensure JDK and lib/*.jar drivers are present.
    pause
    exit /b %errorlevel%
)

echo Starting application...
echo.
java -cp "bin;lib/*" com.timetable.ui.MainApp

pause
