# Faqeer database alignment

**13 original proposed table names** (from previous design comparison) + **1 extra table (`exams`) required for Yasir's timetable**. This is a reconstruction of column details, not a certified copy of Faqeer's exact original SQL.

| Table | Why it exists | Keys and relationships |
|---|---|---|
| `users` | Students log in | `id` PK, `email` UNIQUE; password PBKDF2 hash |
| `courses` | Course catalogue | `id` PK, `course_code` UNIQUE |
| `student_courses` | User enrolled in courses | `id` PK, FK `user_id→users`, `course_id→courses` |
| `course_results` | Grade/credits for weighted GPA | `id` PK, FK `student_course_id→student_courses` UNIQUE |
| `assignments` | Academic work | `id` PK, FK `user_id→users`, optional FK student_course_id |
| `personal_tasks` | Personal work | `id` PK, FK `user_id→users` |
| `attendance_sessions` | Scheduled course sessions | `id` PK, FK `student_course_id→student_courses` |
| `attendance_records` | Per-student present/absent | `id` PK, FK `attendance_session_id→attendance_sessions`, `user_id→users` |
| `habits` | Habit definitions / current streak | `id` PK, FK `user_id→users` |
| `habit_logs` | Check-in per day | `id` PK, FK `habit_id→habits`; unique habit/day |
| `notifications` | Persistent inbox | `id` PK, FK `user_id→users` |
| `quizzes` | Scheduled quizzes | `id` PK, FK `user_id→users` |
| `quiz_results` | Every quiz attempt | `id` PK, FK `user_id→users`, optional `quiz_id→quizzes` |
| **`exams`** | **Extra table: Yasir's exam timetable** | `id` PK, FK `user_id→users` |

**How to create:** in MySQL Workbench run `database/01_schema.sql` once on a fresh MySQL Server; it creates `nexora_swing`. No Flyway, no 23-table former schema, no existing user data migration.

**SQL specifics:** InnoDB engine, `utf8mb4`, foreign keys, date-valued due/session/check-in fields, and check constraints. All UI input is bound via JDBC prepared statement parameters; no SQL concatenation of untrusted user strings.

**What the schema does not cover:** public university registration, CMS/Oracle sync, attendance policy configuration, fitness data, analytics events, password-reset email, or any feature not in Yasir's six console modules.
