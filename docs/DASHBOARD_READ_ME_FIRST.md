# Dashboard UI - exact explanation for the viva

## What changed?
Only the Swing presentation changed. It now uses real SQL results instead of a plain text dashboard:
1. **Summary cards:** course count and weighted GPA via `AcademicBridge`, attendance percentage from the saved attendance records, and open tasks from `Repository`.
2. **Next up:** reads assignments/personal tasks/quizzes from `Repository` and calls `WorkBridge.prioritize`, which uses Yasir's original `TaskMinHeap`. Lower `daysRemaining - taskWeight` scores are extracted first.
3. **Attendance progress:** `JProgressBar` displays present / total sessions; shows *No data* when there are no attendance records. This is a combined student-level percentage, not a separate calculation for each course.
4. **Upcoming quizzes:** filters recorded `UPCOMING` quizzes to today's date or later, then sorts them by date for display. This does NOT modify the quiz scheduling or the MinHeap.
5. **Alerts and habits:** shows the counts from existing MySQL tables. Buttons navigate to the existing Habits & Alerts tab.
6. **Refresh and buttons:** `ActionListener` calls the existing tab change or refresh method. No new backend endpoint is introduced.

## How to explain one click
Click **Open Work Planning** -> Java Swing button runs its `ActionListener` -> it selects tab index 2 -> `NexoraSwingApp` reloads Work Planning -> `WorkBridge` calls custom MinHeap over MySQL records -> the table displays the ranked tasks.

## What is still the same?
- Existing MySQL schema `nexora_swing` (14 tables).
- Authentication, PBKDF2 hashing, and separate Register screen.
- Yasir's six modules and data structures.
- Faqeer-aligned database integration.
- No new third-party UI libraries.
- All SQL insert/update/delete commands remain in the existing Repository class.

## Questions the professor might ask

**Q: Does Swing calculate task priority?**  No. It displays `WorkBridge.prioritize`, which calls Yasir's `TaskMinHeap` and uses his score formula.

**Q: How does the progress bar work?**  We count saved present attendance sessions and divide by all recorded sessions. `JProgressBar` displays the percentage. Empty data is handled safely.

**Q: What happens when I click a dashboard card?**  Swing's `ActionListener` changes the selected tab; the tab reloads from the existing repository.

**Q: Is the dashboard data real?**  Yes. The app queries the logged-in user's `nexora_swing` tables. The preview screenshot in this package uses sample values for illustration only.

**Q: Why create DashboardView.java?**  So UI layout stays separate from JDBC and DSA. It makes the code easier to explain and test.

## Windows installation: use either approach
1. **Patch:** Open the existing Swing project folder containing `RUN_WINDOWS.ps1`, back up `NexoraSwingApp.java`, then extract the PATCH ZIP into that folder with overwrite. No database changes.
2. **Full version:** Extract FULL ZIP to a separate folder and launch `RUN_WINDOWS.ps1`. It connects to the same `nexora_swing` database unless you change the DB URL.

Run `TEST_WINDOWS.ps1` and then launch the app. Dashboard values will match your own database records, not any illustrative preview.
