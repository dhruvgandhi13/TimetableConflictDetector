USE timetable_db;
SELECT e.entry_id, e.day_of_week, e.slot_number, t.time_range,
       e.batch_id, s.title AS subject_name, a.name AS teacher_name, e.room_number
FROM timetable_entries e
JOIN time_slots t ON t.slot_number=e.slot_number
JOIN teachers a ON a.teacher_id=e.teacher_id
JOIN subjects s ON s.subject_code=e.subject_code
ORDER BY CASE e.day_of_week WHEN 'MONDAY' THEN 1 WHEN 'TUESDAY' THEN 2
 WHEN 'WEDNESDAY' THEN 3 WHEN 'THURSDAY' THEN 4 WHEN 'FRIDAY' THEN 5
 WHEN 'SATURDAY' THEN 6 ELSE 7 END, e.slot_number, e.batch_id;