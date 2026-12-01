// Importing my custom modules
import academicprogress.AcademicProgress;
import attendance.Attendance;
import authentication.Authentication;
import java.util.Scanner;
import notificationsandalerts.NotificationsAndAlerts;
import quizandexam.QuizAndExam;
import workplanning.WorkPlanning;

public class NexoraApp {

    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);

        // Instantiate all 6 modules
        Authentication auth = new Authentication();
        // All other modules receive the shared Authentication instance so they
        // can authorize operations (login required) without duplicating logic.
        AcademicProgress academic = new AcademicProgress(auth);
        WorkPlanning work = new WorkPlanning(auth);
        Attendance attendance = new Attendance(auth);
        NotificationsAndAlerts alerts = new NotificationsAndAlerts(auth);
        QuizAndExam quiz = new QuizAndExam(auth);

        int choice = 0;

        System.out.println("=========================================");
        System.out.println("       NEXORA - STUDENT DASHBOARD");
        System.out.println("=========================================");

        do {
            // Show the current session at the top of the menu so it is clear
            // whether the user is logged in before picking a module.
            System.out.println("\n" + auth.sessionBanner());

            System.out.print(
                "--- MAIN MENU ---" +
                "\n1. Authentication (Login/Register)" +
                "\n2. Academic Progress (Courses & GPA)" +
                "\n3. Work Planning (Priority Queue)" +
                "\n4. Attendance System" +
                "\n5. Habits & Alerts (Notifications)" +
                "\n6. Quiz & Exam Module" +
                "\n7. Exit NEXORA" +
                "\nEnter choice: "
            );

            // Use the safe reader so a non-integer (e.g. "abc") no longer
            // crashes the whole app. The original code called input.nextInt()
            // directly, which threw InputMismatchException and left the bad
            // token in the buffer, looping the menu forever.
            choice = Authentication.readInt(input, -1);

            // Wrap in try-catch to prevent the whole app from crashing on one module's error
            try {
                if (choice == 1) {
                    auth.runMenu(input);
                }
                else if (choice == 2) {
                    // Authorization: Academic Progress requires a logged-in user.
                    if (!auth.isLoggedIn()) {
                        System.out.println("\nACCESS DENIED: Please login first (Main Menu -> 1).");
                    } else {
                        academic.runMenu(input);
                    }
                }
                else if (choice == 3) {
                    if (!auth.isLoggedIn()) {
                        System.out.println("\nACCESS DENIED: Please login first (Main Menu -> 1).");
                    } else {
                        work.runMenu(input);
                    }
                }
                else if (choice == 4) {
                    if (!auth.isLoggedIn()) {
                        System.out.println("\nACCESS DENIED: Please login first (Main Menu -> 1).");
                    } else {
                        attendance.runMenu(input);
                    }
                }
                else if (choice == 5) {
                    if (!auth.isLoggedIn()) {
                        System.out.println("\nACCESS DENIED: Please login first (Main Menu -> 1).");
                    } else {
                        alerts.runMenu(input);
                    }
                }
                else if (choice == 6) {
                    if (!auth.isLoggedIn()) {
                        System.out.println("\nACCESS DENIED: Please login first (Main Menu -> 1).");
                    } else {
                        quiz.runMenu(input);
                    }
                }
                else if (choice == 7) {
                    System.out.println("\nThank you for using NEXORA! Exiting...");
                }
                else {
                    System.out.println("\nERROR: Please enter a number between 1 to 7.");
                }
            } catch (RuntimeException e) {
                // This catches exceptions thrown from your modules
                System.out.println("\nSYSTEM ERROR: " + e.getMessage());
            }

        } while(choice != 7 && !Authentication.isInputExhausted());

        input.close();
    }
}
