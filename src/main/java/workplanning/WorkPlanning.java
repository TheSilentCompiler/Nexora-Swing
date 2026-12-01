package workplanning;

import authentication.Authentication;
import java.util.Scanner;

// ==========================================
// 1. ENTITY CLASS
// ==========================================
class Task {
    int taskId;
    String title;
    int daysRemaining;
    int taskWeight;
    int priorityScore;

    public Task(int taskId, String title, int daysRemaining, int taskType) {
        this.taskId = taskId;
        this.title = title;
        this.daysRemaining = daysRemaining;
        
        // Task Type: 1 = Quiz/Exam (Weight 5), 2 = Assignment (Weight 3), 3 = Personal (Weight 1)
        if (taskType == 1) {
            this.taskWeight = 5;
        } else if (taskType == 2) {
            this.taskWeight = 3;
        } else {
            this.taskWeight = 1;
        }

        // Priority Formula: Lower score = Higher Priority
        this.priorityScore = daysRemaining - taskWeight;
    }

    public void displayTask() {
        String typeName = "";
        if (taskWeight == 5) typeName = "Exam/Quiz";
        else if (taskWeight == 3) typeName = "Assignment";
        else typeName = "Personal";

        System.out.println(
            "[ID: " + taskId + 
            " | " + title + 
            " | Type: " + typeName + 
            " | Days Left: " + daysRemaining + 
            " | Priority Score: " + priorityScore + "]"
        );
    }
}

// ==========================================
// 2. MIN HEAP (Custom Priority Queue)
// ==========================================
class TaskMinHeap {
    Task[] heap;
    int capacity;
    int size;

    public TaskMinHeap(int capacity) {
        this.capacity = capacity;
        heap = new Task[capacity];
        size = 0;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public boolean isFull() {
        return size == capacity;
    }

    // --- INSERT TASK (O(log n)) ---
    public void insert(Task task) {
        if (isFull()) {
            throw new RuntimeException("Priority Queue is Full.");
        }

        heap[size] = task;
        int current = size;
        size++;

        shiftUp(current);
    }

    private void shiftUp(int index) {
        int current = index;
        while (current > 0) {
            int parent = (current - 1) / 2;
            
            // Compare priority scores (Lower score gets pushed up)
            if (heap[current].priorityScore < heap[parent].priorityScore) {
                Task temp = heap[current];
                heap[current] = heap[parent];
                heap[parent] = temp;
                current = parent;
            } else {
                break;
            }
        }
    }

    // --- EXTRACT HIGHEST PRIORITY (O(log n)) ---
    public Task extractMin() {
        if (isEmpty()) {
            throw new RuntimeException("Priority Queue is Empty.");
        }

        Task highestPriorityTask = heap[0];
        heap[0] = heap[size - 1];
        heap[size - 1] = null; 
        size--;

        shiftDown(0);
        return highestPriorityTask;
    }

    private void shiftDown(int index) {
        int current = index;
        while (true) {
            int smallest = current;
            int left = 2 * current + 1;
            int right = 2 * current + 2;

            if (left < size && heap[left].priorityScore < heap[smallest].priorityScore) {
                smallest = left;
            }
            if (right < size && heap[right].priorityScore < heap[smallest].priorityScore) {
                smallest = right;
            }
            
            if (smallest != current) {
                Task temp = heap[current];
                heap[current] = heap[smallest];
                heap[smallest] = temp;
                current = smallest;
            } else {
                break;
            }
        }
    }

    // --- PEEK (O(1)) ---
    public Task peek() {
        if (isEmpty()) {
            throw new RuntimeException("Priority Queue is Empty.");
        }
        return heap[0];
    }

    // --- DISPLAY ALL TASKS ---
    public void displayHeap() {
        if (isEmpty()) {
            throw new RuntimeException("Priority Queue is Empty.");
        }
        System.out.println("\n--- CURRENT TASK QUEUE (Heap Array Order) ---");
        for (int i = 0; i < size; i++) {
            heap[i].displayTask();
        }
        System.out.println("Total Tasks: " + size);
    }
}

// ==========================================
// 3. MAIN CLASS (MENU DRIVEN)
// ==========================================
public class WorkPlanning {
    
    // Variables moved here so tasks are saved when going back and forth
    private TaskMinHeap taskQueue = new TaskMinHeap(10); // Increased to 10 so it holds more tasks
    private int taskIdCounter = 101;

    // Shared authentication reference used to authorize operations.
    private Authentication auth;

    public WorkPlanning(Authentication auth) {
        this.auth = auth;
    }

    // Changed to runMenu and takes the Scanner from NexoraApp
    public void runMenu(Scanner input) {
        int choice = 0;

        System.out.println("=========================================");
        System.out.println("   NEXORA - WORK PLANNING (PRIORITY QUEUE)");
        System.out.println("=========================================");
        System.out.println(auth.sessionBanner());

        do {
            System.out.print(
                "\n1. Add New Task" +
                "\n2. View All Tasks" +
                "\n3. Check Next Priority Task (Peek)" +
                "\n4. Complete Task (Extract Highest Priority)" +
                "\n5. Back to Main Menu" + // Changed text here
                "\nEnter choice: "
            );

            // Safe read: non-integer input no longer crashes the menu.
            choice = Authentication.readInt(input, -1);

            if (choice == 1) {
                // Authorization (defense-in-depth).
                if (!auth.isLoggedIn()) {
                    System.out.println("ACCESS DENIED: Login required to add a task.");
                    continue;
                }
                try {
                    System.out.print("Enter Task Title: ");
                    String title = input.nextLine();
                    
                    System.out.print("Enter Days Remaining until Deadline: ");
                    int days = Authentication.readInt(input, -1);
                    
                    System.out.println("Select Task Type: 1 (Exam/Quiz), 2 (Assignment), 3 (Personal)");
                    System.out.print("Enter Type: ");
                    int type = Authentication.readInt(input, -1);

                    // Validation: title must not be blank.
                    if (title == null || title.trim().isEmpty()) {
                        throw new RuntimeException("Task title cannot be empty.");
                    }
                    // Validation: days remaining cannot be negative.
                    if (days < 0) {
                        throw new RuntimeException("Days remaining cannot be negative.");
                    }
                    // Validation: task type must be 1, 2, or 3.
                    // (Previously any value other than 1 or 2 silently became "Personal".)
                    if (type < 1 || type > 3) {
                        throw new RuntimeException("Task type must be 1, 2, or 3.");
                    }

                    Task newTask = new Task(taskIdCounter++, title.trim(), days, type);
                    taskQueue.insert(newTask);
                    System.out.println("SUCCESS: Task added to Priority Queue.");
                } catch (RuntimeException e) {
                    System.out.println("ERROR: " + e.getMessage());
                }
            }
            else if (choice == 2) {
                try {
                    taskQueue.displayHeap();
                } catch (RuntimeException e) {
                    System.out.println("ERROR: " + e.getMessage());
                }
            }
            else if (choice == 3) {
                try {
                    Task nextTask = taskQueue.peek();
                    System.out.println("\n>>> NEXT URGENT TASK <<<");
                    nextTask.displayTask();
                } catch (RuntimeException e) {
                    System.out.println("ERROR: " + e.getMessage());
                }
            }
            else if (choice == 4) {
                if (!auth.isLoggedIn()) {
                    System.out.println("ACCESS DENIED: Login required to complete a task.");
                    continue;
                }
                try {
                    Task completedTask = taskQueue.extractMin();
                    System.out.println("\n>>> TASK COMPLETED & REMOVED <<<");
                    completedTask.displayTask();
                } catch (RuntimeException e) {
                    System.out.println("ERROR: " + e.getMessage());
                }
            }
            else if (choice == 5) {
                System.out.println("Returning to Main Menu...");
            }
            else {
                System.out.println("Please enter number between 1 to 5.");
            }
        } while(choice != 5 && !Authentication.isInputExhausted());
        
        // Notice: NO input.close() here!
    }
}