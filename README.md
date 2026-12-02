# NEXORA — simplified Swing DSA semester project

**Java 21 · Java Swing · MySQL 8 · JDBC · Custom data structures**

This is a **new, separate version** of Nexora designed around Yasir's seven-file `NEOXRA_fixed.zip` backend and the **13 named tables** from Faqeer's earlier database proposal, with only one additional `exams` table for the implemented exam timetable. It is **not** a conversion of the previously uploaded JavaFX/Spring Boot project and must **not** be installed over that project.

## Dashboard redesign (v1.2, frontend-only)

The **Dashboard** now uses real MySQL results to display four useful cards (courses, weighted GPA, attendance and open work), a session-based attendance progress bar, ranked tasks and quizzes via **Yasir's existing MinHeap**, future-dated quizzes, unread notifications, and clickable shortcuts to the existing modules. The refresh button reloads the current database values. Existing Academics, Attendance, Work Planning, Habits and Quiz screens also receive small styling improvements.

**No MySQL migrations or backend DSA algorithms changed.** The priority formula is still `daysRemaining - taskWeight`, where lower scores are processed first. Dashboard UI code is isolated in `src/main/java/swing/DashboardView.java`; source of truth remains `Repository.java` and the teammate `*Bridge` classes.

There is also a clear launcher `src/main/java/Main.java` calling `swing.NexoraSwingApp.main(args)`. The original `NexoraApp.java` remains as Yasir's console prototype. The Maven launcher now selects `Main`. You may open `Main.java` and use **Run Java** in VS Code if Maven has resolved the MySQL JDBC driver, or keep using `RUN_WINDOWS.ps1` (recommended, because it configures MySQL credentials).

**Test the new dashboard** without a database using `TEST_WINDOWS.ps1` (now runs `DashboardViewTest` as well). Then start your existing `nexora_swing` database and verify Dashboard navigation, session attendance calculations, and updates after adding/finishing a task or taking a quiz.

---

## Quick start on Windows

1. **Keep** your old working `Nexora` and `Nexora- Github` folders unchanged.
2. Extract this ZIP to a *new* folder such as `D:\3rd semester\dsa\Nexora-Swing`.
3. Install/use **JDK 21+** and **MySQL Server 8+**. Check `java -version`.
4. Open **MySQL Workbench**. Connect to your local MySQL Server. Choose **File → Open SQL Script**, select `database/01_schema.sql`, click the **lightning bolt**. This creates an entirely new database called **`nexora_swing`** with 14 tables. **Do not run it in your old `nexora` database.**
5. Open PowerShell in the extracted folder and run:

   ```powershell
   powershell -ExecutionPolicy Bypass -File .\RUN_WINDOWS.ps1
   ```

6. Enter MySQL username (`root` if applicable) and **MySQL password** when asked. The script uses environment variables; it does not save credentials in source files.
7. In Swing, **Create account**, then **Sign in**. This is a new database; accounts from the JavaFX project are not imported.
8. Start in **Academics** by adding a course; then test Attendance, Work Planning, Habits, Quiz & Exams.

First run needs internet to download Maven and MySQL Connector/J dependencies. Maven Wrapper files (`mvnw.cmd`, `.mvn/wrapper/...`) are included; no global Maven installation is needed.

### If it fails to connect to MySQL

- Confirm MySQL Server service is running and Workbench can connect.
- Confirm you executed `database/01_schema.sql`, and `nexora_swing` appears under Schemas.
- Confirm your MySQL user/password and port `3306`.
- If you use another port, edit `NEXORA_DB_URL` in `RUN_WINDOWS.ps1`.
- Do **not** import the existing 23-table Flyway schema. This edition deliberately uses a different schema.

### Offline Java algorithm tests (no MySQL needed)

```powershell
powershell -ExecutionPolicy Bypass -File .\TEST_WINDOWS.ps1
```

This compiles all Java files with `javac` and runs `SelfTest` on the DSA integrations and password hashing.

## Features and actual DSA mappings

| Screen | Original Yasir file & DSA | Added Swing/MySQL adapter |
|---|---|---|
| Authentication | `authentication/Authentication.java` — AVL user index | `authentication/AuthBridge.java`; secure PBKDF2 password hashing |
| Academics | `academicprogress/AcademicProgress.java` — Doubly Linked List, recursive GPA, QuickSort | `AcademicBridge.java` and **new** `CourseHashTable.java` (separate chaining) |
| Work Planning | `workplanning/WorkPlanning.java` — custom **MinHeap** and its **original priority formula** | `WorkBridge.java` loads tasks from SQL and extracts MinHeap order |
| Attendance | `attendance/Attendance.java` — Circular Linked List & custom Stack | `AttendanceBridge.java` and SQL |
| Habits & Alerts | `notificationsandalerts/NotificationsAndAlerts.java` — Linked List and FIFO Queue | `HabitAlertBridge.java` and SQL |
| Quiz & Exams | `quizandexam/QuizAndExam.java` — Quiz Stack, AVL results, linked exam timetable | `QuizBridge.java` and SQL |

**Priority:** `score = daysRemaining - taskWeight`; task weights: quiz/exam=5, assignment=3, personal=1. **Smaller scores come out first** (Yasir's implementation). Do not use the old Spring Boot application's `importance×10+urgency` formula in this new submission.

**Hash Table:** A custom hash table adds a faster *course-code lookup* index alongside Yasir's original linked-list course storage. **Arrays remain** where they are essential to Yasir's other algorithms (the array-backed MinHeap, quiz question options, QuickSort) — those should not be removed.

## Database design

`database/01_schema.sql` has **14 tables:** the thirteen previously identified from Faqeer's proposal (`users`, `courses`, `student_courses`, `course_results`, `assignments`, `personal_tasks`, `attendance_sessions`, `attendance_records`, `habits`, `habit_logs`, `notifications`, `quizzes`, `quiz_results`) **plus `exams`** (required by Yasir's `ExamTimetableList`).

**Provenance:** Exact original SQL column definitions from Faqeer's 13-table file could not be re-opened for this build. The 13 *table names* were confirmed from our prior comparison; their column definitions and constraints in `01_schema.sql` are **reconstructed for integration**, not guaranteed to be identical to Faqeer's original script. Have Faqeer review/approve schema before presenting it as his design.

The SQL is **schema only**, no passwords, secret keys or shared user data. Other than `exams`, no additional functional tables were invented.

## Code and ownership

- `src/main/java/NexoraApp.java` remains Yasir's original *console* application entry point, kept for reference and viva.
- **Run Swing via `swing.NexoraSwingApp`**, automatically launched by `RUN_WINDOWS.ps1`.
- `src/main/java/{authentication,academicprogress,workplanning,attendance,notificationsandalerts,quizandexam}` contain Yasir's full original modules, with two clearly documented tiny adaptations (`AuthAVLTree` database import, and AVL duplicate-result counting / text rendering).
- `src/main/java/swing` contains the new Swing frontend, simple JDBC access, account hashing and the integration repository.
- `src/test/java/swing/SelfTest.java` tests DSA basics without MySQL.

Read `docs/SOURCE_MAP.md`, `docs/TEAM_DEMO_AND_TESTS.md`, and `docs/DATABASE_MAPPING.md` before your viva.

## Deliberate scope limits

This is a **local desktop academic project**, not a hosted multi-user web application. It has no Spring Boot REST server, no LMS/Oracle CMS integration, and no automatic attendance import. Quiz questions are Yasir's **two fixed DSA questions**; the GUI uses his Stack for Previous, and the result AVL displays the latest score per student while MySQL keeps all attempts. Attendance Undo only tracks additions made **during the current application session** (MySQL saves the actual attendance records). GPA is a weighted GPA across the user's enrolled courses; it does not implement multi-semester repeat policy or official university grade regulations.

## Submission caution

You should run the full Swing + MySQL manual test on your Windows computer **before** replacing the old GitHub repository or recording a video. The Java compilation and algorithm tests are verified, but a live MySQL service and interactive Swing UI could not be exercised in this build environment.

## Registration screen & optional sample data (v1.1)

Click **Create account** on the login screen to open a **separate Register screen**, enter a valid student email, a password of 8+ characters, and its confirmation. Once registered, return to **Sign in**. The database contains **no preinstalled demo users or passwords**.

For a quick demo after registering, open `database/03_optional_demo_for_registered_account.sql` in MySQL Workbench. Change `@demo_email` to your registered account email, execute it, and sign in again. The script adds clearly labeled demo academic records, tasks, attendance, a habit, a notification, a quiz and an exam, without changing the old `nexora` database. It is optional; your own manually created data works equally well.

Team Project:
Frontend + Integration
   Name: Muhammad Bilal(Team Leader)
   CMS: 023-25-0026
   Email: bilalsoomro.bscsf25@iba-suk.edu.pk

Backened
   Name: Yasir Hussain
   CMS: 023-25-0127
   Email: yasirhussain.bscsf25@gmail.com

Database
   Name: Faqeer Bilal Ahmed 
   CMS: 023-25-0030
   Email: faqeerbilal.bscsf25@gmail.com
