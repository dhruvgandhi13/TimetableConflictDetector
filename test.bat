@echo off
title Timetable Conflict Detector - JDBC Verification Test Runner
cd /d "%~dp0"

echo ============================================================================
echo   RUNNING JDBC VERIFICATION TEST SUITE (10 TEST CASES)
echo ============================================================================
echo.

if not exist "bin" mkdir bin
javac --release 17 -cp "lib/*" -d bin src\com\timetable\model\*.java src\com\timetable\exception\*.java src\com\timetable\db\*.java src\com\timetable\service\*.java src\com\timetable\ui\*.java src\com\timetable\test\*.java 2>nul
if errorlevel 1 (
    javac -cp "lib/*" -d bin src\com\timetable\model\*.java src\com\timetable\exception\*.java src\com\timetable\db\*.java src\com\timetable\service\*.java src\com\timetable\ui\*.java src\com\timetable\test\*.java
)

java -cp "bin;lib/*" com.timetable.test.TimetableVerificationTest

echo.
pause
