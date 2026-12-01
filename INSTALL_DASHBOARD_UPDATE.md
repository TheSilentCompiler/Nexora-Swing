# Nexora Swing — Dashboard Update (v1.2)

Apply to your **existing Swing project** only, not to your JavaFX version.

## Option 1: Patch your current project (recommended)
1. Close Nexora Swing.
2. Open the current Swing project folder in VS Code (the one with `RUN_WINDOWS.ps1`).
3. In the PowerShell terminal, create a backup of its main Swing screen:

   ```powershell
   Copy-Item .\src\main\java\swing\NexoraSwingApp.java .\src\main\java\swing\NexoraSwingApp.java.beforeDashboard.bak
   ```
4. Download `Nexora_Swing_Dashboard_Update_PATCH.zip` into Downloads and run:

   ```powershell
   Expand-Archive -Path "$env:USERPROFILE\Downloads\Nexora_Swing_Dashboard_Update_PATCH.zip" -DestinationPath "." -Force
   ```
5. Run offline tests:

   ```powershell
   powershell -ExecutionPolicy Bypass -File .\TEST_WINDOWS.ps1
   ```
6. Start Nexora normally using `RUN_WINDOWS.ps1`. Sign in with the SAME `nexora_swing` student account. No new database or new registration is needed.

## Option 2: Full source package
Extract `Nexora_Swing_Enhanced_Dashboard_COMPLETE.zip` to a new folder. The new version will use your existing `nexora_swing` MySQL database, so do not rerun schema creation.

## What changed?
- New `DashboardView.java`: live metrics, attendance bar, MinHeap-ranked tasks, future quizzes, notifications, clicks and refresh.
- Updated `NexoraSwingApp.java`: dashboard hookup and minor styling for the other screens.
- New `Main.java`: clear Swing launcher for `main()` in a single file; `pom.xml` points to Main.
- `DashboardViewTest.java`: checks calculations and clicks without MySQL.
- **Unchanged:** Yasir's Java/DSA algorithms, DB schema, registration logic, core repositories, and MySQL startup script.

## Quick verification
- A course count matches Academics; GPA follows course results.
- Attendance percentage matches attendance records; 'No data' appears for empty accounts.
- 'Open Work Planning' opens the work tab and shows MinHeap priority scores.
- Clicking quizzes and alerts cards navigates to their tabs.
- 'Refresh overview' reloads current data after changes.

> This local desktop project is prepared for your academic viva. Actual live MySQL interaction still needs your Windows verification. The preview screenshot contains illustrative data only.
