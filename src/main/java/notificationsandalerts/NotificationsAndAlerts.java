package notificationsandalerts;

import authentication.Authentication;
import java.util.Scanner;

// ==========================================
// 1. ENTITY CLASSES
// ==========================================
class Habit {
    int habitId;
    String habitName;
    int streakCount;
    String lastCompletedDate;

    public Habit(int habitId, String habitName) {
        this.habitId = habitId;
        this.habitName = habitName;
        this.streakCount = 0;
        this.lastCompletedDate = "None";
    }

    public void displayHabit() {
        System.out.println(
            "[ID: " + habitId + 
            " | Habit: " + habitName + 
            " | Streak: " + streakCount + " days" + 
            " | Last Done: " + lastCompletedDate + "]"
        );
    }
}

class Notification {
    int notificationId;
    String message;

    public Notification(int id, String message) {
        this.notificationId = id;
        this.message = message;
    }

    public void displayNotification() {
        System.out.println("[Alert ID: " + notificationId + "] " + message);
    }
}

// ==========================================
// 2. NODE CLASSES
// ==========================================
class HabitNode {
    Habit data;
    HabitNode next;

    public HabitNode(Habit data) {
        this.data = data;
        this.next = null;
    }
}

class NotificationNode {
    Notification data;
    NotificationNode next;

    public NotificationNode(Notification data) {
        this.data = data;
        this.next = null;
    }
}

// ==========================================
// 3. CUSTOM QUEUE FOR NOTIFICATIONS (FIFO)
// ==========================================
class AlertQueue {
    NotificationNode front;
    NotificationNode rear;
    int count;

    public AlertQueue() {
        this.front = null;
        this.rear = null;
        this.count = 0;
    }

    boolean isEmpty() {
        return front == null;
    }

    // --- ENQUEUE (O(1)) ---
    void enqueue(Notification notif) {
        NotificationNode newNode = new NotificationNode(notif);
        
        if (isEmpty()) {
            front = rear = newNode;
        } else {
            rear.next = newNode;
            rear = newNode;
        }
        count++;
    }

    // --- DEQUEUE (O(1)) ---
    Notification dequeue() {
        if (isEmpty()) {
            throw new RuntimeException("Notification Queue is Empty.");
        }

        Notification notif = front.data;
        front = front.next;
        count--;

        if (front == null) {
            rear = null;
        }
        return notif;
    }

    void displayAllAlerts() {
        if (isEmpty()) {
            throw new RuntimeException("Notification Queue is Empty.");
        }

        NotificationNode current = front;
        System.out.println("\n--- PENDING ALERTS ---");
        while (current != null) {
            current.data.displayNotification();
            current = current.next;
        }
        System.out.println("Total Pending Alerts: " + count);
    }
}

// ==========================================
// 4. LINKED LIST FOR HABITS
// ==========================================
class HabitTrackerList {
    HabitNode head;
    HabitNode tail;
    int count;

    public HabitTrackerList() {
        this.head = null;
        this.tail = null;
        this.count = 0;
    }

    // --- ADD HABIT (O(1) with tail) ---
    void addHabit(Habit habit) {
        HabitNode newNode = new HabitNode(habit);

        if (head == null) {
            head = tail = newNode;
        } else {
            tail.next = newNode;
            tail = newNode;
        }
        count++;
    }

    // --- UPDATE STREAK (O(n)) ---
    Habit updateStreak(int habitId, String date) {
        HabitNode current = head;
        while (current != null) {
            if (current.data.habitId == habitId) {
                current.data.streakCount++;
                current.data.lastCompletedDate = date;
                return current.data;
            }
            current = current.next;
        }
        throw new RuntimeException("Habit ID " + habitId + " not found.");
    }

    // --- DELETE HABIT (O(n)) ---
    void deleteHabit(int habitId) {
        if (head == null) {
            throw new RuntimeException("Habit Tracker is Empty.");
        }

        if (head.data.habitId == habitId) {
            head = head.next;
            if (head == null) tail = null;
            count--;
            return;
        }

        HabitNode current = head;
        while (current.next != null) {
            if (current.next.data.habitId == habitId) {
                if (current.next == tail) {
                    tail = current;
                }
                current.next = current.next.next;
                count--;
                return;
            }
            current = current.next;
        }
        throw new RuntimeException("Habit ID " + habitId + " not found.");
    }

    void displayHabits() {
        if (head == null) {
            throw new RuntimeException("Habit Tracker is Empty.");
        }

        HabitNode current = head;
        System.out.println("\n--- YOUR HABITS ---");
        while (current != null) {
            current.data.displayHabit();
            current = current.next;
        }
    }

    // --- SORT HABITS BY STREAK (Custom QuickSort) ---
    void displayBestHabits() {
        if (head == null || head.next == null) {
            throw new RuntimeException("Not enough habits to sort.");
        }

        // Convert to Array for QuickSort
        Habit[] habitArray = new Habit[count];
        HabitNode current = head;
        int i = 0;
        while (current != null) {
            habitArray[i++] = current.data;
            current = current.next;
        }

        quickSort(habitArray, 0, habitArray.length - 1);

        System.out.println("\n--- TOP HABITS (Sorted by Streak) ---");
        for (int j = 0; j < habitArray.length; j++) {
            habitArray[j].displayHabit();
        }
    }

    private void quickSort(Habit[] arr, int leftIdx, int rightIdx) {
        if (leftIdx >= rightIdx) {
            return;
        }

        int i = leftIdx;
        int j = rightIdx;
        int pivot = arr[leftIdx].streakCount; // Pivot is streak count

        while (i <= j) {
            while (arr[i].streakCount > pivot) i += 1; // Descending order
            while (arr[j].streakCount < pivot) j -= 1;

            if (i <= j) {
                Habit temp = arr[i];
                arr[i] = arr[j];
                arr[j] = temp;
                i += 1;
                j -= 1;
            }
        }
        quickSort(arr, leftIdx, j);
        quickSort(arr, i, rightIdx);
    }
}

// ==========================================
// 5. MAIN CLASS
// ==========================================
public class NotificationsAndAlerts {
    
    // 1. Variables moved here so data persists across menu visits
    private HabitTrackerList habitList = new HabitTrackerList();
    private AlertQueue alertQueue = new AlertQueue();
    private int habitIdCounter = 1;
    private int alertIdCounter = 1001;

    // Shared authentication reference used to authorize operations.
    private Authentication auth;

    public NotificationsAndAlerts(Authentication auth) {
        this.auth = auth;
    }

    // 2. Method changed to runMenu, passing the Scanner from NexoraApp
    public void runMenu(Scanner input) {
        int choice = 0;

        System.out.println("=========================================");
        System.out.println("      NEXORA - HABITS & ALERTS MODULE");
        System.out.println("=========================================");
        System.out.println(auth.sessionBanner());

        do {
            System.out.print(
                "\n1. Create New Habit" +
                "\n2. Log Habit (Update Streak)" +
                "\n3. View All Habits" +
                "\n4. Delete Habit" +
                "\n5. View Best Habits (Sorted)" +
                "\n6. Process Next Alert (Dequeue)" +
                "\n7. View All Pending Alerts" +
                "\n8. Back to Main Menu" + // Changed text here
                "\nEnter choice: "
            );

            // Safe read: non-integer input no longer crashes the menu.
            choice = Authentication.readInt(input, -1);

            if (choice == 1) {
                // Authorization: a logged-in user is required to create a habit.
                if (!auth.isLoggedIn()) {
                    System.out.println("ACCESS DENIED: Login required to create a habit.");
                    continue;
                }
                try {
                    System.out.print("Enter Habit Name (e.g., Drink Water): ");
                    String name = input.nextLine();

                    // Validation: habit name must not be blank.
                    if (name == null || name.trim().isEmpty()) {
                        throw new RuntimeException("Habit name cannot be empty.");
                    }
                    name = name.trim();
                    
                    Habit newHabit = new Habit(habitIdCounter++, name);
                    habitList.addHabit(newHabit);
                    
                    // Automatically generate an alert
                    Notification alert = new Notification(alertIdCounter++, "New habit '" + name + "' created. Let's start!");
                    alertQueue.enqueue(alert);
                    
                    System.out.println("SUCCESS: Habit created.");
                } catch (RuntimeException e) {
                    System.out.println("ERROR: " + e.getMessage());
                }
            }
            else if (choice == 2) {
                if (!auth.isLoggedIn()) {
                    System.out.println("ACCESS DENIED: Login required to log a habit.");
                    continue;
                }
                try {
                    System.out.print("Enter Habit ID to log: ");
                    int id = Authentication.readInt(input, -1);
                    System.out.print("Enter Date (e.g., 25-Nov): ");
                    String date = input.nextLine();

                    // Validation: date must not be blank; ID must be positive.
                    if (id <= 0) {
                        throw new RuntimeException("Habit ID must be a positive number.");
                    }
                    if (date == null || date.trim().isEmpty()) {
                        throw new RuntimeException("Date cannot be empty.");
                    }

                    Habit updatedHabit = habitList.updateStreak(id, date.trim());
                    
                    // Generate alert for streak update
                    Notification alert = new Notification(alertIdCounter++, "Streak updated! You are on a " + updatedHabit.streakCount + "-day streak for '" + updatedHabit.habitName + "'.");
                    alertQueue.enqueue(alert);
                    
                    System.out.println("SUCCESS: Habit logged. Streak is now " + updatedHabit.streakCount + ".");
                } catch (RuntimeException e) {
                    System.out.println("ERROR: " + e.getMessage());
                }
            }
            else if (choice == 3) {
                try {
                    habitList.displayHabits();
                } catch (RuntimeException e) {
                    System.out.println("ERROR: " + e.getMessage());
                }
            }
            else if (choice == 4) {
                if (!auth.isLoggedIn()) {
                    System.out.println("ACCESS DENIED: Login required to delete a habit.");
                    continue;
                }
                try {
                    System.out.print("Enter Habit ID to delete: ");
                    int id = Authentication.readInt(input, -1);
                    if (id <= 0) {
                        throw new RuntimeException("Habit ID must be a positive number.");
                    }
                    habitList.deleteHabit(id);
                    System.out.println("SUCCESS: Habit deleted.");
                } catch (RuntimeException e) {
                    System.out.println("ERROR: " + e.getMessage());
                }
            }
            else if (choice == 5) {
                try {
                    habitList.displayBestHabits();
                } catch (RuntimeException e) {
                    System.out.println("ERROR: " + e.getMessage());
                }
            }
            else if (choice == 6) {
                try {
                    Notification notif = alertQueue.dequeue();
                    System.out.println("\n>>> PROCESSING ALERT <<<");
                    notif.displayNotification();
                } catch (RuntimeException e) {
                    System.out.println("ERROR: " + e.getMessage());
                }
            }
            else if (choice == 7) {
                try {
                    alertQueue.displayAllAlerts();
                } catch (RuntimeException e) {
                    System.out.println("ERROR: " + e.getMessage());
                }
            }
            else if (choice == 8) {
                System.out.println("Returning to Main Menu...");
            }
            else {
                System.out.println("Please enter number between 1 to 8.");
            }
        } while(choice != 8 && !Authentication.isInputExhausted());
        
        // Notice: NO input.close() here!
    }
}