# Source code to DSA — quick viva map

## 1. Login: AVL tree, persistence and security

`NexoraSwingApp.showLogin()` → `authentication.AuthBridge.register/login()` → `Db` → MySQL `users`.

`AuthBridge` loads database IDs with `AuthAVLTree.importUser()` and confirms login IDs using `containsUserId()`. That class reuses Yasir's AVL insertion, rotations and search. **Authentication is verified by a securely hashed password stored in MySQL**; the original prototype's educational `hashPassword` method is not used by the Swing login. `Passwords.java` uses random-salt PBKDF2.

## 2. Courses: linked list + custom Hash Table

`NexoraSwingApp.academics()` → `Repository.courses()` → SQL join `student_courses` → `courses` → `course_results`.

`AcademicBridge` rebuilds Yasir's `AcademicList` (doubly linked list) for GPA and loads `CourseHashTable` by course code. `CourseHashTable.get(code)` normalizes casing/whitespace, computes a bucket index, and walks the chain to handle collisions. **Average expected lookup O(1)**; worst-case O(n) under collisions. It does not replace the linked list or original QuickSort.

Mark-to-letter mapping is from Yasir's `Course.calculateGrade()`. The demo GPA uses the same weighted formula, `sum(gradePoints * credits) / sum(credits)`.

## 3. Work Planning: MinHeap

`NexoraSwingApp.work()` → `Repository.assignments/tasks/activeQuizzes()` → `WorkBridge.prioritize()` → original `TaskMinHeap.insert()/extractMin()`.

Yasir's exact priority formula is `score = daysRemaining - taskWeight`, with weights quiz=5, assignment=3, personal=1. Smaller score = higher priority. Heap insertion and extraction are O(log n), peek O(1). The SQL rows provide the current task set; the heap is recalculated for each screen refresh. Completing a task updates SQL; the next refresh rebuilds the heap.

## 4. Attendance: circular list + Stack

`NexoraSwingApp.attendance()` → `Repository.addAttendance()` inserts `attendance_sessions` + `attendance_records` in one JDBC transaction → `AttendanceBridge.added()` uses Yasir's `CircularAttendanceList.addRecord` and `UndoStack.push`.

Undo pops the last session-added record ID, deletes it from MySQL, and refreshes the circular list. Stored attendance survives a restart; the Undo Stack does **not**.

## 5. Habits + notifications: linked list and Queue

`Habits & Alerts` tab → `Repository.habits/unreadAlerts()` → `HabitAlertBridge.loadHabits/loadAlerts()`.

Yasir's `HabitTrackerList.addHabit()` forms a singly linked list; his `AlertQueue.enqueue/dequeue()` is a **FIFO linked queue**. `Process next (FIFO)` marks the oldest unread MySQL notification as read. `Log today` adds a habit log and generates a notification in a transaction.

## 6. Quiz & Exam: Stack, AVL, linked list

The GUI shows Yasir's **two fixed sample DSA questions**. `QuizBridge.recordAnswer()/previousAnswer()` use his `QuizNavigationStack`. After finishing, `Repository.addResult()` stores the result in `quiz_results` and can complete a scheduled quiz.

`QuizBridge.loadResults()` inserts results into Yasir's `ResultAVLTree`; `leaderboard()` formats the same AVL + QuickSort leaderboard. Yasir keyed the AVL by `studentId`, so later attempts replace the visible AVL score for that user. **MySQL preserves every attempt**. `ExamTimetableList` also loads persisted `exams` and displays them using the original linked list.

## 7. Database isolation

`Db.java` is the only raw JDBC connection helper; `Repository.java` uses prepared statements for user data. All relevant entity operations filter by the current `user_id`. `NexoraSwingApp` never executes SQL itself. The fresh DB is `nexora_swing`; **do not overwrite** the old JavaFX database `nexora`.

## Source preservation notes

Five of Yasir's seven Java files are unchanged. We made two small internal adapters:
- `authentication/Authentication.java`: `importUser` and `containsUserId` added to the original AVL class for persistent IDs.
- `quizandexam/QuizAndExam.java`: avoid incrementing AVL node count when the same student submits another attempt; `leaderboardText` for Swing display.

The original menu entry `NexoraApp.java` is included but is **not** the new app's launch class. The Swing version launches `swing.NexoraSwingApp`.


## Frontend-only redesign (v1.2)

- `src/main/java/Main.java` — straightforward Swing `main()` entry point (delegates to `swing.NexoraSwingApp.main()`).
- `src/main/java/swing/NexoraSwingApp.java` — existing Swing modules, enhanced tab styling, and dashboard hookup. No core DSA formulas change.
- `src/main/java/swing/DashboardView.java` — loads MySQL summaries using `Repository`; displays interactive cards, attendance bar, custom-MinHeap-ranked tasks, future quizzes and alerts; no SQL writes.
- `src/test/java/swing/DashboardViewTest.java` — tests dashboard attendance counts, future quiz filtering, tab navigation and refresh in headless mode.

**Important viva trace:** Dashboard -> `DashboardView.load(repo)` -> `Repository.assignments()/tasks()/activeQuizzes()` -> `WorkBridge.prioritize()` -> **Yasir's original `TaskMinHeap`** -> ordered rows shown by Swing.
