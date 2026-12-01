package quizandexam;

import authentication.Authentication;
import java.util.Scanner;

// ==========================================
// 1. ENTITY CLASSES
// ==========================================
class Question {
    String questionText;
    String[] options;
    int correctOption; // 1, 2, 3, or 4
    String subject;

    public Question(String questionText, String[] options, int correctOption, String subject) {
        this.questionText = questionText;
        this.options = options;
        this.correctOption = correctOption;
        this.subject = subject;
    }
}

class QuizResult {
    int studentId;
    int score;
    String subject;

    public QuizResult(int studentId, int score, String subject) {
        this.studentId = studentId;
        this.score = score;
        this.subject = subject;
    }
}

class Exam {
    String subject;
    String date;
    String weekTopic;

    public Exam(String subject, String date, String weekTopic) {
        this.subject = subject;
        this.date = date;
        this.weekTopic = weekTopic;
    }
}

// ==========================================
// 2. NODE CLASSES
// ==========================================
class AVLNode {
    QuizResult data;
    int height;
    AVLNode left;
    AVLNode right;

    public AVLNode(QuizResult data) {
        this.data = data;
        this.height = 1;
        this.left = null;
        this.right = null;
    }
}

class ExamNode {
    Exam data;
    ExamNode next;

    public ExamNode(Exam data) {
        this.data = data;
        this.next = null;
    }
}

class StackNode {
    int answeredOption;
    StackNode next;

    public StackNode(int answeredOption) {
        this.answeredOption = answeredOption;
        this.next = null;
    }
}

// ==========================================
// 3. STACK (Quiz Navigation)
// ==========================================
class QuizNavigationStack {
    StackNode top;

    public QuizNavigationStack() {
        this.top = null;
    }

    boolean isEmpty() {
        return top == null;
    }

    void push(int option) {
        StackNode newNode = new StackNode(option);
        newNode.next = top;
        top = newNode;
    }

    int pop() {
        if (isEmpty()) {
            throw new RuntimeException("No previous question to undo.");
        }
        int option = top.answeredOption;
        top = top.next;
        return option;
    }
}

// ==========================================
// 4. AVL TREE (Quiz Results & Leaderboard)
// ==========================================
class ResultAVLTree {
    private AVLNode root;
    private int count;

    public ResultAVLTree() {
        this.root = null;
        this.count = 0;
    }

    private int height(AVLNode node) {
        if (node == null) return 0;
        return node.height;
    }

    private int max(int a, int b) {
        if (a > b) return a;
        return b;
    }

    private void updateHeight(AVLNode node) {
        if (node != null) {
            node.height = 1 + max(height(node.left), height(node.right));
        }
    }

    private int getBalanceFactor(AVLNode node) {
        if (node == null) return 0;
        return height(node.left) - height(node.right);
    }

    private AVLNode rotateRight(AVLNode y) {
        AVLNode x = y.left;
        AVLNode T2 = x.right;
        x.right = y;
        y.left = T2;
        updateHeight(y);
        updateHeight(x);
        return x;
    }

    private AVLNode rotateLeft(AVLNode x) {
        AVLNode y = x.right;
        AVLNode T2 = y.left;
        y.left = x;
        x.right = T2;
        updateHeight(x);
        updateHeight(y);
        return y;
    }

    // --- INSERT RESULT ---
    public void insertResult(QuizResult result) {
        // Swing adapter fix: one AVL key per student; later attempts update the node.
        // The database still stores the complete attempt history.
        boolean alreadyPresent = containsStudent(root, result.studentId);
        root = insertRecursive(root, result);
        if (!alreadyPresent) count++;
    }

    private boolean containsStudent(AVLNode node, int id) {
        if (node == null) return false;
        if (node.data.studentId == id) return true;
        return containsStudent(id < node.data.studentId ? node.left : node.right, id);
    }

    // GUI adapter: same original AVL traversal and QuickSort, formatted as text.
    public String leaderboardText() {
        if (root == null) return "No quiz results yet.";
        QuizResult[] items = new QuizResult[count];
        int[] index = {0};
        extractToArray(root, items, index);
        quickSort(items, 0, count - 1);
        StringBuilder out = new StringBuilder("Leaderboard (latest attempt per student):\n");
        for (int i=0;i<count;i++) {
            out.append(i+1).append(". Student ").append(items[i].studentId)
               .append("  •  ").append(items[i].score).append(" points  •  ")
               .append(items[i].subject).append('\n');
        }
        return out.toString();
    }

    private AVLNode insertRecursive(AVLNode node, QuizResult result) {
        if (node == null) {
            return new AVLNode(result);
        }

        if (result.studentId < node.data.studentId) {
            node.left = insertRecursive(node.left, result);
        } else if (result.studentId > node.data.studentId) {
            node.right = insertRecursive(node.right, result);
        } else {
            // Update existing result if same student takes another quiz
            node.data = result;
            return node;
        }

        updateHeight(node);
        int balance = getBalanceFactor(node);

        if (balance > 1 && result.studentId < node.left.data.studentId) 
            return rotateRight(node);
        if (balance < -1 && result.studentId > node.right.data.studentId) 
            return rotateLeft(node);
        if (balance > 1 && result.studentId > node.left.data.studentId) {
            node.left = rotateLeft(node.left);
            return rotateRight(node);
        }
        if (balance < -1 && result.studentId < node.right.data.studentId) {
            node.right = rotateRight(node.right);
            return rotateLeft(node);
        }
        return node;
    }

    // --- EXTRACT FOR LEADERBOARD ---
    public void displayLeaderboard() {
        if (root == null) {
            throw new RuntimeException("No quiz results found.");
        }

        QuizResult[] results = new QuizResult[count];
        int[] index = {0};
        extractToArray(root, results, index);

        // Custom Quick Sort (Descending by score)
        quickSort(results, 0, results.length - 1);

        System.out.println("\n--- LEADERBOARD (Sorted by Score) ---");
        for (int i = 0; i < results.length; i++) {
            System.out.println(
                "Rank " + (i + 1) + 
                " | Student ID: " + results[i].studentId + 
                " | Score: " + results[i].score + 
                " | Subject: " + results[i].subject
            );
        }
    }

    private void extractToArray(AVLNode node, QuizResult[] arr, int[] index) {
        if (node == null) return;
        extractToArray(node.left, arr, index);
        arr[index[0]++] = node.data;
        extractToArray(node.right, arr, index);
    }

    private void quickSort(QuizResult[] arr, int leftIdx, int rightIdx) {
        if (leftIdx >= rightIdx) return;
        int i = leftIdx;
        int j = rightIdx;
        int pivot = arr[leftIdx].score;

        while (i <= j) {
            while (arr[i].score > pivot) i += 1;
            while (arr[j].score < pivot) j -= 1;
            if (i <= j) {
                QuizResult temp = arr[i];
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
// 5. LINKED LIST (Exam Timetable)
// ==========================================
class ExamTimetableList {
    ExamNode head;
    ExamNode tail;

    public ExamTimetableList() {
        this.head = null;
        this.tail = null;
    }

    void addExam(Exam exam) {
        ExamNode newNode = new ExamNode(exam);
        if (head == null) {
            head = tail = newNode;
        } else {
            tail.next = newNode;
            tail = newNode;
        }
    }

    void displayTimetable() {
        if (head == null) {
            throw new RuntimeException("Exam timetable is empty.");
        }
        ExamNode current = head;
        System.out.println("\n--- EXAM TIMETABLE ---");
        while (current != null) {
            System.out.println(
                "[Subject: " + current.data.subject + 
                " | Date: " + current.data.date + 
                " | Week Topic: " + current.data.weekTopic + "]"
            );
            current = current.next;
        }
    }
}

// ==========================================
// 6. MAIN CLASS
// ==========================================
public class QuizAndExam {
    
    // Variables moved here so data persists across menu visits
    private ResultAVLTree resultTree = new ResultAVLTree();
    private ExamTimetableList timetable = new ExamTimetableList();

    // Shared authentication reference used to authorize operations.
    private Authentication auth;

    public QuizAndExam(Authentication auth) {
        this.auth = auth;
    }

    // Simulated Quiz Data (Changed from static to instance method)
    private Question[] getQuizQuestions() {
        Question[] quiz = new Question[2];
        quiz[0] = new Question(
            "What is the time complexity of Binary Search?", 
            new String[]{"1. O(n)", "2. O(log n)", "3. O(n^2)", "4. O(1)"}, 
            2, "DSA"
        );
        quiz[1] = new Question(
            "Which data structure uses LIFO?", 
            new String[]{"1. Queue", "2. Array", "3. Stack", "4. Linked List"}, 
            3, "DSA"
        );
        return quiz;
    }

    // Changed to runMenu and takes Scanner from NexoraApp
    public void runMenu(Scanner input) {
        int choice = 0;

        System.out.println("=========================================");
        System.out.println("         NEXORA - QUIZ & EXAM MODULE");
        System.out.println("=========================================");
        System.out.println(auth.sessionBanner());

        do {
            System.out.print(
                "\n1. Attempt Quiz" +
                "\n2. View Leaderboard (Instant Results)" +
                "\n3. Add Exam to Timetable" +
                "\n4. View Exam Timetable" +
                "\n5. Back to Main Menu" + // Changed text here
                "\nEnter choice: "
            );

            // Safe read: non-integer input no longer crashes the menu.
            choice = Authentication.readInt(input, -1);

            if (choice == 1) {
                // Authorization: a logged-in user is required to attempt a quiz.
                if (!auth.isLoggedIn()) {
                    System.out.println("ACCESS DENIED: Login required to attempt the quiz.");
                    continue;
                }
                try {
                    // Use the logged-in user's ID instead of asking for it.
                    // Previously the quiz let you type ANY Student ID, which
                    // allowed recording results under someone else's ID.
                    int studentId = auth.getLoggedInUserId();
                    System.out.println("Logged in as Student ID: " + studentId);

                    Question[] questions = getQuizQuestions();
                    QuizNavigationStack answerStack = new QuizNavigationStack();
                    int score = 0;
                    int currentQ = 0;

                    System.out.println("\nStarting Quiz... Type '-1' to go back to previous question.");
                    
                    while (currentQ < questions.length) {
                        // Exit the quiz cleanly if stdin is exhausted.
                        if (Authentication.isInputExhausted()) {
                            System.out.println("\nInput ended; aborting quiz.");
                            break;
                        }
                        System.out.println("\nQ" + (currentQ + 1) + ": " + questions[currentQ].questionText);
                        for (String opt : questions[currentQ].options) {
                            System.out.println(opt);
                        }
                        System.out.print("Enter option (1-4) or -1 to undo: ");
                        int ans = Authentication.readInt(input, -2);

                        if (ans == -1) {
                            try {
                                int previousAnswer = answerStack.pop();
                                currentQ--;
                                // Revert score if the previous answer was correct
                                if (previousAnswer == questions[currentQ].correctOption) {
                                    score--;
                                }
                                System.out.println("Reverted to Q" + (currentQ + 1));
                            } catch (RuntimeException e) {
                                System.out.println("ERROR: " + e.getMessage());
                            }
                        } else {
                            // Validation: answer must be 1, 2, 3, or 4.
                            // (Previously any value other than the correct one
                            // was silently accepted and scored as wrong.)
                            if (ans < 1 || ans > 4) {
                                System.out.println("ERROR: Please enter an option between 1 and 4 (or -1 to undo).");
                                continue;
                            }
                            answerStack.push(ans);
                            if (ans == questions[currentQ].correctOption) {
                                score++;
                            }
                            currentQ++;
                        }
                    }

                    System.out.println("\nQuiz Completed! Your Score: " + score + "/" + questions.length);
                    
                    // Insert into AVL Tree
                    QuizResult result = new QuizResult(studentId, score, "DSA");
                    resultTree.insertResult(result);
                    System.out.println("Result saved to leaderboard.");
                    
                } catch (RuntimeException e) {
                    System.out.println("ERROR: " + e.getMessage());
                }
            }
            else if (choice == 2) {
                try {
                    resultTree.displayLeaderboard();
                } catch (RuntimeException e) {
                    System.out.println("ERROR: " + e.getMessage());
                }
            }
            else if (choice == 3) {
                // Authorization: only a logged-in user can add an exam.
                if (!auth.isLoggedIn()) {
                    System.out.println("ACCESS DENIED: Login required to add an exam.");
                    continue;
                }
                try {
                    System.out.print("Enter Subject: ");
                    String sub = input.nextLine();
                    System.out.print("Enter Date (e.g., 30-Nov): ");
                    String date = input.nextLine();
                    System.out.print("Enter Week Topic: ");
                    String topic = input.nextLine();

                    // Validation: none of the exam fields may be blank.
                    if (sub == null || sub.trim().isEmpty()) {
                        throw new RuntimeException("Subject cannot be empty.");
                    }
                    if (date == null || date.trim().isEmpty()) {
                        throw new RuntimeException("Date cannot be empty.");
                    }
                    if (topic == null || topic.trim().isEmpty()) {
                        throw new RuntimeException("Week topic cannot be empty.");
                    }

                    Exam newExam = new Exam(sub.trim(), date.trim(), topic.trim());
                    timetable.addExam(newExam);
                    System.out.println("SUCCESS: Exam added to timetable.");
                } catch (RuntimeException e) {
                    System.out.println("ERROR: " + e.getMessage());
                }
            }
            else if (choice == 4) {
                try {
                    timetable.displayTimetable();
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