-- NEXORA SWING: integration schema aligned to Faqeer's 13 proposed table names.
-- Additional table: exams, required by Yasir's ExamTimetableList.
-- This is a NEW, separate database. Never run against existing nexora.
CREATE DATABASE IF NOT EXISTS nexora_swing CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE nexora_swing;

CREATE TABLE IF NOT EXISTS users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  email VARCHAR(190) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS courses (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  course_code VARCHAR(40) NOT NULL UNIQUE,
  course_title VARCHAR(140) NOT NULL,
  credit_hours INT NOT NULL,
  CONSTRAINT chk_course_credits CHECK (credit_hours BETWEEN 1 AND 10)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS student_courses (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  course_id BIGINT NOT NULL,
  semester VARCHAR(50) NOT NULL DEFAULT 'Current',
  UNIQUE KEY uniq_student_course (user_id, course_id),
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS course_results (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  student_course_id BIGINT NOT NULL UNIQUE,
  marks DECIMAL(5,2) NOT NULL,
  letter_grade VARCHAR(4) NOT NULL,
  grade_points DECIMAL(4,2) NOT NULL,
  FOREIGN KEY (student_course_id) REFERENCES student_courses(id) ON DELETE CASCADE,
  CONSTRAINT chk_marks CHECK (marks BETWEEN 0 AND 100)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS assignments (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  student_course_id BIGINT NULL,
  title VARCHAR(180) NOT NULL,
  due_date DATE NOT NULL,
  status ENUM('OPEN','DONE') NOT NULL DEFAULT 'OPEN',
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  FOREIGN KEY (student_course_id) REFERENCES student_courses(id) ON DELETE SET NULL,
  INDEX idx_assignments_open (user_id,status,due_date)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS personal_tasks (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  title VARCHAR(180) NOT NULL,
  due_date DATE NOT NULL,
  status ENUM('OPEN','DONE') NOT NULL DEFAULT 'OPEN',
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  INDEX idx_tasks_open (user_id,status,due_date)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS attendance_sessions (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  student_course_id BIGINT NOT NULL,
  session_date DATE NOT NULL,
  UNIQUE KEY uniq_course_session (student_course_id,session_date),
  FOREIGN KEY (student_course_id) REFERENCES student_courses(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS attendance_records (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  attendance_session_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  is_present BOOLEAN NOT NULL,
  UNIQUE KEY uniq_attendance_person (attendance_session_id,user_id),
  FOREIGN KEY (attendance_session_id) REFERENCES attendance_sessions(id) ON DELETE CASCADE,
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS habits (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  habit_name VARCHAR(140) NOT NULL,
  streak_count INT NOT NULL DEFAULT 0,
  last_completed_date DATE NULL,
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS habit_logs (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  habit_id BIGINT NOT NULL,
  log_date DATE NOT NULL,
  UNIQUE KEY uniq_habit_day (habit_id,log_date),
  FOREIGN KEY (habit_id) REFERENCES habits(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS notifications (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  message VARCHAR(400) NOT NULL,
  is_read BOOLEAN NOT NULL DEFAULT FALSE,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  INDEX idx_notification_inbox (user_id,is_read,created_at)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS quizzes (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  title VARCHAR(160) NOT NULL,
  subject VARCHAR(100) NOT NULL,
  scheduled_date DATE NOT NULL,
  status ENUM('UPCOMING','COMPLETED') NOT NULL DEFAULT 'UPCOMING',
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS quiz_results (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  quiz_id BIGINT NULL,
  subject VARCHAR(100) NOT NULL,
  score INT NOT NULL,
  total_questions INT NOT NULL,
  taken_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  FOREIGN KEY (quiz_id) REFERENCES quizzes(id) ON DELETE SET NULL,
  CONSTRAINT chk_quiz_score CHECK (score>=0 AND score<=total_questions)
) ENGINE=InnoDB;

-- Only added table: the original Yasir backend has an exam timetable linked list.
CREATE TABLE IF NOT EXISTS exams (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  subject VARCHAR(100) NOT NULL,
  exam_date DATE NOT NULL,
  week_topic VARCHAR(200) NOT NULL,
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;
