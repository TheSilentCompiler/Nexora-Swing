# Functional test plan — new Swing edition

## Java DSA tests

From project root run `powershell -ExecutionPolicy Bypass -File .\TEST_WINDOWS.ps1`. Expected final line: `ALL SELF-TESTS PASSED`. This tests Hash Table, linked-list GPA, MinHeap ordering, attendance Stack, notification Queue, quiz Stack, habit list, PBKDF2.

## Manual integration checks — requires MySQL

1. Run the SQL schema in Workbench and verify 14 tables under `nexora_swing`.
2. Run `RUN_WINDOWS.ps1`. Register a new student email and sign in. Close and reopen, then sign in again (MySQL persistence).
3. **Academics:** add CS-201 with 3 credits and 90 marks. Search `cs-201` with **Hash lookup** (case-insensitive). Add a second course and confirm weighted GPA; update marks; close and reopen to confirm results.
4. **Work Planning:** create a personal task and an assignment with similar dates; add a DSA quiz in Quiz & Exams. Return to Work Planning and observe score ordering. Explain smaller score wins with Yasir's formula. Mark a personal/assignment task done and verify it disappears after restart.
5. **Attendance:** mark Present and Absent on *different dates* for a course. Confirm percentage. Click Undo once; confirm the last record disappears. Restart the application and confirm records remain, but session Undo does not.
6. **Habits & Alerts:** create a habit, log it today, confirm streak=1 and a notification appears; create another notification; process next FIFO; confirm only the oldest is marked read. Restart and confirm persisted data.
7. **Quiz & Exams:** add a scheduled **DSA** quiz, select it and click **Attempt DSA sample**. Exercise Previous (Stack). Finish the two questions and show the score in **Show recent results** and **AVL leaderboard**. Add an exam and show **Linked exam list**. Restart and confirm both persisted.
8. **Isolation:** create a second user. Check that the second account cannot view or edit the first account's courses, assignments, attendance, habits, alerts, or quiz attempts. (The AVL leaderboard is intentionally across all users.)
9. **Error handling:** try duplicate same-day attendance; it should show a friendly database error and leave the DB unchanged. Try duplicate course enrollment; should reject. No password should be displayed in the video or committed to the repository.

**Current verification status:** source compiles and standalone algorithm tests pass; **MySQL and interactive Swing flow have not been executed inside this build container**. Complete the manual checks above on Windows before claiming full end-to-end functionality.

## 5–8 minute DSA video outline

- **Bilal (intro + UI + conclusion):** app purpose, login, academic Hash lookup, attendance circular list and Undo Stack.
- **Yasir (core DSA):** task MinHeap and actual teammate formula; show source for insert/shiftUp/extractMin; quiz answer Stack and AVL leaderboard.
- **Faqeer (SQL):** 14-table database, key relationships, JDBC persistence after restart, one example SELECT.
- **Bilal (conclusion):** one-sentence verification of 6 modules, SQL, DSA and limits. Show names and roll numbers in title card/video description.

Your prior JavaFX-specific PPT/script and 23-table documentation **do not accurately describe this new Swing project**; replace or revise them before recording the submission video.
