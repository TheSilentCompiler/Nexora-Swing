package attendance;

import authentication.Authentication;
import java.util.Scanner;

// ==========================================
// 1. ENTITY CLASS
// ==========================================
class AttendanceRecord {
    String date;
    String courseCode;
    boolean isPresent;

    public AttendanceRecord(String date, String courseCode, boolean isPresent) {
        this.date = date;
        this.courseCode = courseCode;
        this.isPresent = isPresent;
    }

    public void displayRecord() {
        String status = isPresent ? "Present" : "Absent";
        System.out.println("[Date: " + date + " | Course: " + courseCode + " | Status: " + status + "]");
    }
}

// ==========================================
// 2. NODE CLASS (Used for both CLL and Stack)
// ==========================================
class Node {
    AttendanceRecord data;
    Node next;

    public Node(AttendanceRecord data) {
        this.data = data;
        this.next = null;
    }
}

// ==========================================
// 3. CIRCULAR LINKED LIST (Attendance History)
// ==========================================
class CircularAttendanceList {
    Node head;
    Node tail;
    int count;

    public CircularAttendanceList() {
        this.head = null;
        this.tail = null;
        this.count = 0;
    }

    boolean isEmpty() {
        return head == null;
    }

    // --- ADD RECORD (O(1) due to tail pointer) ---
    void addRecord(AttendanceRecord record) {
        Node newNode = new Node(record);

        if (isEmpty()) {
            head = newNode;
            newNode.next = head;
            tail = newNode;
        } else {
            tail.next = newNode;
            newNode.next = head;
            tail = newNode;
        }
        count++;
    }

    // --- DELETE LAST RECORD (For Undo Feature) ---
    void deleteLastRecord() {
        if (isEmpty()) {
            throw new RuntimeException("Attendance List is Empty.");
        }

        if (head == tail) { // Only one node
            head = null;
            tail = null;
        } else {
            Node current = head;
            while (current.next != tail) {
                current = current.next;
            }
            current.next = tail.next; // Point back to head
            tail = current;
        }
        count--;
    }

    // --- CALCULATE PERCENTAGE & AT-RISK WARNING ---
    void displayStats() {
        if (isEmpty()) {
            throw new RuntimeException("Attendance List is Empty.");
        }

        Node current = head;
        int totalClasses = 0;
        int presentCount = 0;

        System.out.println("\n--- ATTENDANCE HISTORY ---");
        do {
            current.data.displayRecord();
            totalClasses++;
            if (current.data.isPresent) {
                presentCount++;
            }
            current = current.next;
        } while (current != head);

        double percentage = ((double) presentCount / totalClasses) * 100;
        
        System.out.println("--------------------------");
        System.out.println("Total Classes: " + totalClasses);
        System.out.println("Present: " + presentCount + " | Absent: " + (totalClasses - presentCount));
        System.out.println("Attendance %: " + String.format("%.2f", percentage) + "%");

        // At-Risk Warning (Assuming 75% is the limit)
        if (percentage < 75.0) {
            System.out.println("WARNING: You are at risk! Attendance is below 75%.");
        } else {
            System.out.println("STATUS: You are safe.");
        }
        System.out.println("--------------------------");
    }
}

// ==========================================
// 4. STACK (Undo Feature)
// ==========================================
class UndoStack {
    Node top;

    public UndoStack() {
        this.top = null;
    }

    boolean isEmpty() {
        return top == null;
    }

    void push(AttendanceRecord record) {
        Node newNode = new Node(record);
        newNode.next = top;
        top = newNode;
    }

    AttendanceRecord pop() {
        if (isEmpty()) {
            throw new RuntimeException("Undo Stack is Empty.");
        }
        AttendanceRecord record = top.data;
        top = top.next;
        return record;
    }
}

// ==========================================
// 5. MAIN CLASS
// ==========================================
public class Attendance {
    
    // Variables moved here so attendance data persists across menu visits
    private CircularAttendanceList attendanceList = new CircularAttendanceList();
    private UndoStack undoStack = new UndoStack();

    // Shared authentication reference used to authorize operations.
    private Authentication auth;

    public Attendance(Authentication auth) {
        this.auth = auth;
    }

    // Changed to runMenu and takes the Scanner from NexoraApp
    public void runMenu(Scanner input) {
        int choice = 0;

        System.out.println("=========================================");
        System.out.println("      NEXORA - ATTENDANCE SYSTEM");
        System.out.println("=========================================");
        System.out.println(auth.sessionBanner());

        do {
            System.out.print(
                "\n1. Mark Attendance" +
                "\n2. Undo Last Attendance" +
                "\n3. View Attendance Stats & At-Risk Warning" +
                "\n4. Back to Main Menu" + // Changed text here
                "\nEnter choice: "
            );

            // Safe read: non-integer input no longer crashes the menu.
            choice = Authentication.readInt(input, -1);

            if (choice == 1) {
                // Authorization (defense-in-depth).
                if (!auth.isLoggedIn()) {
                    System.out.println("ACCESS DENIED: Login required to mark attendance.");
                    continue;
                }
                try {
                    System.out.print("Enter Date (e.g., 25-Nov): ");
                    String date = input.nextLine();
                    
                    System.out.print("Enter Course Code: ");
                    String course = input.nextLine();
                    
                    System.out.print("Were you present? (1 for Yes, 0 for No): ");
                    int status = Authentication.readInt(input, -1);

                    // Validation: date and course must not be blank.
                    if (date == null || date.trim().isEmpty()) {
                        throw new RuntimeException("Date cannot be empty.");
                    }
                    if (course == null || course.trim().isEmpty()) {
                        throw new RuntimeException("Course code cannot be empty.");
                    }
                    // Validation: status must be exactly 0 or 1.
                    // (Previously any value other than 1 was silently treated as absent.)
                    if (status != 0 && status != 1) {
                        throw new RuntimeException("Status must be 1 (Present) or 0 (Absent).");
                    }
                    
                    boolean isPresent = (status == 1);
                    AttendanceRecord newRecord = new AttendanceRecord(date.trim(), course.trim(), isPresent);
                    
                    // Add to history (Circular List) and Undo Stack
                    attendanceList.addRecord(newRecord);
                    undoStack.push(newRecord);
                    
                    System.out.println("SUCCESS: Attendance marked.");
                } catch (RuntimeException e) {
                    System.out.println("ERROR: " + e.getMessage());
                }
            }
            else if (choice == 2) {
                if (!auth.isLoggedIn()) {
                    System.out.println("ACCESS DENIED: Login required to undo attendance.");
                    continue;
                }
                try {
                    // Pop from stack and remove from list
                    AttendanceRecord removed = undoStack.pop();
                    attendanceList.deleteLastRecord();
                    System.out.println("\n>>> UNDO SUCCESSFUL <<<");
                    System.out.print("Removed Record: ");
                    removed.displayRecord();
                } catch (RuntimeException e) {
                    System.out.println("ERROR: " + e.getMessage());
                }
            }
            else if (choice == 3) {
                try {
                    attendanceList.displayStats();
                } catch (RuntimeException e) {
                    System.out.println("ERROR: " + e.getMessage());
                }
            }
            else if (choice == 4) {
                System.out.println("Returning to Main Menu...");
            }
            else {
                System.out.println("Please enter number between 1 to 4.");
            }
        } while(choice != 4 && !Authentication.isInputExhausted());
        
        // Notice: NO input.close() here!
    }
}