-- OPTIONAL NEXORA SWING DEMO DATA (run AFTER creating a real account in the app).
-- Uses only the new nexora_swing schema; never touches the old nexora database.
-- Replace the example email below with the email you registered in the Swing app.
-- This creates sample courses, grades, tasks, attendance, quiz, habit and alert.
-- Demo records use recognizable DEMO names. Run once per registered account.
USE nexora_swing;
SET @demo_email = 'demo.student@example.com';
SET @demo_user = (SELECT id FROM users WHERE email = @demo_email LIMIT 1);
SELECT @demo_email AS selected_email, @demo_user AS selected_user_id;
-- If selected_user_id is NULL, STOP: create the account first or correct the email.

INSERT INTO courses(course_code,course_title,credit_hours)
SELECT 'DEMO-CS201','Data Structures',3 WHERE @demo_user IS NOT NULL
AND NOT EXISTS (SELECT 1 FROM courses WHERE course_code='DEMO-CS201');
INSERT INTO courses(course_code,course_title,credit_hours)
SELECT 'DEMO-CS203','Computer Networks',3 WHERE @demo_user IS NOT NULL
AND NOT EXISTS (SELECT 1 FROM courses WHERE course_code='DEMO-CS203');
INSERT INTO student_courses(user_id,course_id,semester)
SELECT @demo_user,c.id,'Semester 3' FROM courses c
WHERE c.course_code IN ('DEMO-CS201','DEMO-CS203') AND @demo_user IS NOT NULL
AND NOT EXISTS (SELECT 1 FROM student_courses sc WHERE sc.user_id=@demo_user AND sc.course_id=c.id);
INSERT INTO course_results(student_course_id,marks,letter_grade,grade_points)
SELECT sc.id, 87.00, 'A-',3.67 FROM student_courses sc JOIN courses c ON c.id=sc.course_id
WHERE sc.user_id=@demo_user AND c.course_code='DEMO-CS201'
AND NOT EXISTS(SELECT 1 FROM course_results cr WHERE cr.student_course_id=sc.id);
INSERT INTO course_results(student_course_id,marks,letter_grade,grade_points)
SELECT sc.id, 82.00, 'B',3.00 FROM student_courses sc JOIN courses c ON c.id=sc.course_id
WHERE sc.user_id=@demo_user AND c.course_code='DEMO-CS203'
AND NOT EXISTS(SELECT 1 FROM course_results cr WHERE cr.student_course_id=sc.id);
INSERT INTO assignments(user_id,student_course_id,title,due_date)
SELECT @demo_user,sc.id,'DEMO - DSA linked list exercise',DATE_ADD(CURDATE(),INTERVAL 2 DAY)
FROM student_courses sc JOIN courses c ON c.id=sc.course_id
WHERE sc.user_id=@demo_user AND c.course_code='DEMO-CS201'
AND NOT EXISTS(SELECT 1 FROM assignments a WHERE a.user_id=@demo_user AND a.title='DEMO - DSA linked list exercise');
INSERT INTO personal_tasks(user_id,title,due_date)
SELECT @demo_user,'DEMO - Review Java Swing',DATE_ADD(CURDATE(),INTERVAL 1 DAY)
WHERE @demo_user IS NOT NULL AND NOT EXISTS(SELECT 1 FROM personal_tasks p WHERE p.user_id=@demo_user AND p.title='DEMO - Review Java Swing');
INSERT INTO attendance_sessions(student_course_id,session_date)
SELECT sc.id,DATE_SUB(CURDATE(),INTERVAL 1 DAY) FROM student_courses sc JOIN courses c ON c.id=sc.course_id
WHERE sc.user_id=@demo_user AND c.course_code='DEMO-CS201'
AND NOT EXISTS(SELECT 1 FROM attendance_sessions s WHERE s.student_course_id=sc.id AND s.session_date=DATE_SUB(CURDATE(),INTERVAL 1 DAY));
INSERT INTO attendance_records(attendance_session_id,user_id,is_present)
SELECT s.id,@demo_user,TRUE FROM attendance_sessions s
JOIN student_courses sc ON sc.id=s.student_course_id JOIN courses c ON c.id=sc.course_id
WHERE sc.user_id=@demo_user AND c.course_code='DEMO-CS201' AND s.session_date=DATE_SUB(CURDATE(),INTERVAL 1 DAY)
AND NOT EXISTS(SELECT 1 FROM attendance_records r WHERE r.attendance_session_id=s.id AND r.user_id=@demo_user);
INSERT INTO habits(user_id,habit_name)
SELECT @demo_user,'DEMO - Daily study' WHERE @demo_user IS NOT NULL
AND NOT EXISTS (SELECT 1 FROM habits h WHERE h.user_id=@demo_user AND h.habit_name='DEMO - Daily study');
INSERT INTO notifications(user_id,message)
SELECT @demo_user,'DEMO - Welcome to the new Nexora Swing project' WHERE @demo_user IS NOT NULL
AND NOT EXISTS(SELECT 1 FROM notifications n WHERE n.user_id=@demo_user AND n.message='DEMO - Welcome to the new Nexora Swing project');
INSERT INTO quizzes(user_id,title,subject,scheduled_date)
SELECT @demo_user,'DEMO - Networks quiz','Computer Networks',DATE_ADD(CURDATE(),INTERVAL 3 DAY)
WHERE @demo_user IS NOT NULL AND NOT EXISTS(SELECT 1 FROM quizzes q WHERE q.user_id=@demo_user AND q.title='DEMO - Networks quiz');
INSERT INTO exams(user_id,subject,exam_date,week_topic)
SELECT @demo_user,'Data Structures',DATE_ADD(CURDATE(),INTERVAL 6 DAY),'DEMO - MinHeap and Hash Table'
WHERE @demo_user IS NOT NULL AND NOT EXISTS(SELECT 1 FROM exams e WHERE e.user_id=@demo_user AND e.week_topic='DEMO - MinHeap and Hash Table');
SELECT 'Demo data inserted if the selected account exists. Sign out/in or switch tabs to refresh.' AS note;
