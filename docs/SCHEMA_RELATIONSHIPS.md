# Relationship overview (Mermaid ERD)

```mermaid
erDiagram
    users ||--o{ student_courses : enrolls
    courses ||--o{ student_courses : includes
    student_courses ||--o| course_results : earns
    users ||--o{ assignments : schedules
    student_courses o|--o{ assignments : relates_to
    users ||--o{ personal_tasks : manages
    student_courses ||--o{ attendance_sessions : meets
    attendance_sessions ||--o{ attendance_records : receives
    users ||--o{ attendance_records : attends
    users ||--o{ habits : tracks
    habits ||--o{ habit_logs : logs
    users ||--o{ notifications : reads
    users ||--o{ quizzes : schedules
    quizzes |o--o{ quiz_results : attempts
    users ||--o{ quiz_results : scores
    users ||--o{ exams : plans
```

See `database/01_schema.sql` for the authoritative constraints and columns.
