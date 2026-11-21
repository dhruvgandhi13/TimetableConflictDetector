@echo off
title Timetable Conflict Detector - Automated Test Runner
cd /d "%~dp0"

echo ============================================================================
echo   RUNNING AUTOMATED VERIFICATION TEST SUITE (9 TEST CASES)
echo ============================================================================
echo.

java -cp bin com.timetable.test.TimetableVerificationTest

echo.
pause
