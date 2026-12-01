package academicprogress;

import authentication.Authentication;
import java.util.Scanner;

// ==========================================
// 1. ENTITY CLASS
// ==========================================
class Course {
    String courseCode;
    int creditHours;
    double marks;
    String grade;
    double gradePoint;

    public Course(String courseCode, int creditHours, double marks) {
        this.courseCode = courseCode;
        this.creditHours = creditHours;
        this.marks = marks;
        calculateGrade();
    }

    public void calculateGrade() {
        if (marks >= 93) { grade = "A"; gradePoint = 4.0; }
        else if (marks >= 87) { grade = "A-"; gradePoint = 3.67; }
        else if (marks >= 83) { grade = "B+"; gradePoint = 3.33; }
        else if (marks >= 77) { grade = "B"; gradePoint = 3.00; }
        else if (marks >= 73) { grade = "B-"; gradePoint = 2.67; }
        else if (marks >= 67) { grade = "C+"; gradePoint = 2.33; }
        else if (marks >= 63) { grade = "C"; gradePoint = 2.00; }
        else if (marks >= 60) { grade = "C-"; gradePoint = 1.67; }
        else if (marks >= 40) { grade = "N"; gradePoint = 1.0; }
        else { grade = "F"; gradePoint = 0.0; }
    }

    public void displayCourse() {
        System.out.println(
            "[" + courseCode + 
            " | Credits: " + creditHours + 
            " | Marks: " + marks + 
            " | Grade: " + grade + 
            " | GP: " + gradePoint + "]"
        );
    }
}

// ==========================================
// 2. DOUBLY LINKED LIST NODE
// ==========================================
class Node {
    Course data;
    Node next;
    Node prev;

    public Node(Course data) {
        this.data = data;
        this.next = null;
        this.prev = null;
    }
}

// ==========================================
// 3. ACADEMIC DOUBLY LINKED LIST
// ==========================================
class AcademicList {
    Node head;
    Node tail;
    int count;

    public AcademicList() {
        this.head = null;
        this.tail = null;
        this.count = 0;
    }

    void addCourse(Course course) {
        // Validation: reject duplicate course codes (case-insensitive).
        Node current = head;
        while (current != null) {
            if (current.data.courseCode != null
                    && course.courseCode != null
                    && current.data.courseCode.equalsIgnoreCase(course.courseCode)) {
                throw new RuntimeException("Course " + course.courseCode + " already exists.");
            }
            current = current.next;
        }

        Node newNode = new Node(course);
        if (head == null) {
            head = tail = newNode;
        } else {
            tail.next = newNode;
            newNode.prev = tail;
            tail = newNode;
        }
        count++;
        System.out.println("SUCCESS: Course " + course.courseCode + " added.");
    }

    void updateMarks(String courseCode, double newMarks) {
        // Validation: marks must be within 0-100.
        if (newMarks < 0 || newMarks > 100) {
            throw new RuntimeException("Marks must be between 0 and 100.");
        }
        Node current = head;
        while (current != null) {
            if (current.data.courseCode.equals(courseCode)) {
                current.data.marks = newMarks;
                current.data.calculateGrade();
                System.out.println("SUCCESS: Marks updated for " + courseCode + " to " + newMarks);
                return;
            }
            current = current.next;
        }
        throw new RuntimeException("Course " + courseCode + " not found.");
    }

    void deleteCourse(String courseCode) {
        if (head == null) {
            throw new RuntimeException("Course list is empty.");
        }

        Node current = head;
        while (current != null) {
            if (current.data.courseCode.equals(courseCode)) {
                if (current == head && current == tail) {
                    head = tail = null; 
                } else if (current == head) {
                    head = head.next;
                    head.prev = null;
                } else if (current == tail) {
                    tail = tail.prev;
                    tail.next = null;
                } else {
                    current.prev.next = current.next;
                    current.next.prev = current.prev;
                }
                count--;
                System.out.println("SUCCESS: Course " + courseCode + " deleted.");
                return;
            }
            current = current.next;
        }
        throw new RuntimeException("Course " + courseCode + " not found.");
    }

    public void calculateGPA() {
        if (head == null) {
            throw new RuntimeException("No courses added to calculate GPA.");
        }
        double[] totals = new double[2]; 
        calculateGPARecursive(head, totals);
        
        if (totals[1] == 0) {
            throw new RuntimeException("Total credits is zero.");
        } else {
            double gpa = totals[0] / totals[1];
            System.out.println("\n--- SEMESTER RESULT ---");
            System.out.println("Total Credit Hours: " + totals[1]);
            System.out.println("Total Grade Points: " + String.format("%.2f", totals[0]));
            System.out.println("GPA: " + String.format("%.2f", gpa));
            System.out.println("CGPA: " + String.format("%.2f", gpa)); 
        }
    }

    private void calculateGPARecursive(Node current, double[] totals) {
        if (current == null) {
            return;
        }
        totals[0] += (current.data.gradePoint * current.data.creditHours);
        totals[1] += current.data.creditHours;
        calculateGPARecursive(current.next, totals);
    }

    void displayCourses() {
        if (head == null) {
            throw new RuntimeException("No courses found.");
        }
        Node current = head;
        System.out.println("\n--- COURSE LIST ---");
        while (current != null) {
            current.data.displayCourse();
            current = current.next;
        }
        System.out.println("Total Courses: " + count);
    }

    void displayPerformanceChart() {
        if (head == null || head.next == null) {
            throw new RuntimeException("Not enough courses to sort.");
        }

        Course[] courseArray = new Course[count];
        Node current = head;
        int i = 0;
        while (current != null) {
            courseArray[i++] = current.data;
            current = current.next;
        }

        quickSort(courseArray, 0, courseArray.length - 1);

        System.out.println("\n--- PERFORMANCE CHART (Sorted by Marks) ---");
        for (int j = 0; j < courseArray.length; j++) {
            courseArray[j].displayCourse();
        }
    }

    private void quickSort(Course[] arr, int leftIdx, int rightIdx) {
        if (leftIdx >= rightIdx) {
            return;
        }

        int i = leftIdx;
        int j = rightIdx;
        double pivot = arr[leftIdx].marks;

        while (i <= j) {
            while (arr[i].marks > pivot) i += 1; 
            while (arr[j].marks < pivot) j -= 1;

            if (i <= j) {
                Course temp = arr[i];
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
// 4. MAIN CLASS
// ==========================================
public class AcademicProgress {
    
    // Variables moved here so course data persists across menu visits
    private AcademicList academicList = new AcademicList();

    // Shared authentication reference used to authorize operations.
    // Authorization is enforced by NexoraApp before this menu is opened,
    // and re-checked here as a defense-in-depth measure.
    private Authentication auth;

    public AcademicProgress(Authentication auth) {
        this.auth = auth;
    }

    // Changed to runMenu and takes the Scanner from NexoraApp
    public void runMenu(Scanner input) {
        int choice = 0;

        System.out.println("=========================================");
        System.out.println("     NEXORA - ACADEMIC PROGRESS MODULE");
        System.out.println("=========================================");
        System.out.println(auth.sessionBanner());

        do {
            System.out.print(
                "\n1. Add New Course" +
                "\n2. Update Course Marks" +
                "\n3. Delete Course" +
                "\n4. View All Courses" +
                "\n5. Calculate GPA / CGPA" +
                "\n6. View Performance Chart (Sorted)" +
                "\n7. Back to Main Menu" + // Changed text here
                "\nEnter choice: "
            );

            // Safe read: non-integer input no longer crashes the menu.
            choice = Authentication.readInt(input, -1);

            if (choice == 1) {
                // Authorization (defense-in-depth).
                if (!auth.isLoggedIn()) {
                    System.out.println("ACCESS DENIED: Login required to add a course.");
                    continue;
                }
                try {
                    System.out.print("Enter Course Code (e.g., CS101): ");
                    String code = input.nextLine();
                    System.out.print("Enter Credit Hours: ");
                    int credits = Authentication.readInt(input, -1);
                    System.out.print("Enter Marks (0-100): ");
                    double marks = Authentication.readDouble(input, -1);

                    // Validation: course code must not be blank.
                    if (code == null || code.trim().isEmpty()) {
                        throw new RuntimeException("Course code cannot be empty.");
                    }
                    // Validation: credit hours must be a positive integer.
                    if (credits <= 0) {
                        throw new RuntimeException("Credit hours must be greater than 0.");
                    }
                    // Validation: marks must be within the 0-100 range.
                    if (marks < 0 || marks > 100) {
                        throw new RuntimeException("Marks must be between 0 and 100.");
                    }

                    Course newCourse = new Course(code.trim(), credits, marks);
                    academicList.addCourse(newCourse);
                } catch (RuntimeException e) {
                    System.out.println("ERROR: " + e.getMessage());
                }
            }
            else if (choice == 2) {
                if (!auth.isLoggedIn()) {
                    System.out.println("ACCESS DENIED: Login required to update marks.");
                    continue;
                }
                try {
                    System.out.print("Enter Course Code to Update: ");
                    String code = input.nextLine();
                    System.out.print("Enter New Marks: ");
                    double marks = Authentication.readDouble(input, -1);

                    if (code == null || code.trim().isEmpty()) {
                        throw new RuntimeException("Course code cannot be empty.");
                    }
                    // Range is re-checked inside academicList.updateMarks too.
                    academicList.updateMarks(code.trim(), marks);
                } catch (RuntimeException e) {
                    System.out.println("ERROR: " + e.getMessage());
                }
            }
            else if (choice == 3) {
                if (!auth.isLoggedIn()) {
                    System.out.println("ACCESS DENIED: Login required to delete a course.");
                    continue;
                }
                try {
                    System.out.print("Enter Course Code to Delete: ");
                    String code = input.nextLine();
                    if (code == null || code.trim().isEmpty()) {
                        throw new RuntimeException("Course code cannot be empty.");
                    }
                    academicList.deleteCourse(code.trim());
                } catch (RuntimeException e) {
                    System.out.println("ERROR: " + e.getMessage());
                }
            }
            else if (choice == 4) {
                try {
                    academicList.displayCourses();
                } catch (RuntimeException e) {
                    System.out.println("ERROR: " + e.getMessage());
                }
            }
            else if (choice == 5) {
                try {
                    academicList.calculateGPA();
                } catch (RuntimeException e) {
                    System.out.println("ERROR: " + e.getMessage());
                }
            }
            else if (choice == 6) {
                try {
                    academicList.displayPerformanceChart();
                } catch (RuntimeException e) {
                    System.out.println("ERROR: " + e.getMessage());
                }
            }
            else if (choice == 7) {
                System.out.println("Returning to Main Menu...");
            }
            else {
                System.out.println("Please enter number between 1 to 7.");
            }
        } while(choice != 7 && !Authentication.isInputExhausted());
        
        // Notice: NO input.close() here!
    }
}