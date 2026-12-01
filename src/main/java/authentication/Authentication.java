package authentication;

import java.util.Scanner;

// ==========================================
// 1. ENTITY CLASS
// ==========================================
class User {
    int userId;          // Serial Number (AVL Key)
    String email;
    String passwordHash;

    public User(int userId, String email, String passwordHash) {
        this.userId = userId;
        this.email = email;
        this.passwordHash = passwordHash;
    }
}

// ==========================================
// 2. AVL TREE NODE
// ==========================================
class AVLNode {
    User data;
    int height;
    AVLNode left;
    AVLNode right;

    public AVLNode(User data) {
        this.data = data;
        this.height = 1;
        this.left = null;
        this.right = null;
    }
}

// ==========================================
// 3. AUTHENTICATION AVL TREE
// ==========================================
class AuthAVLTree {
    private AVLNode root;
    private int idCounter;

    public AuthAVLTree() {
        this.root = null;
        this.idCounter = 1001;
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

    private String hashPassword(String password) {
        int hash = 7;
        for (int i = 0; i < password.length(); i++) {
            hash = hash * 31 + password.charAt(i);
        }
        return "hash_" + Math.abs(hash);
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

    // --- VALIDATION HELPERS (do not change hashing/AVL logic) ---

    // A minimal but real email sanity check: non-empty, single '@',
    // a local part and a domain part with at least one dot.
    boolean isValidEmail(String email) {
        if (email == null) return false;
        email = email.trim();
        int at = email.indexOf('@');
        if (at <= 0) return false;                 // must have '@' and a non-empty local part
        int lastAt = email.lastIndexOf('@');
        if (at != lastAt) return false;            // exactly one '@'
        String domain = email.substring(at + 1);
        if (domain.length() < 3) return false;     // need at least "x.y"
        int dot = domain.lastIndexOf('.');
        if (dot <= 0 || dot == domain.length() - 1) return false; // dot not first/last
        return true;
    }

    // Minimum 6 characters, at least one letter and one digit.
    boolean isValidPassword(String password) {
        if (password == null || password.length() < 6) return false;
        boolean hasLetter = false;
        boolean hasDigit = false;
        for (int i = 0; i < password.length(); i++) {
            char c = password.charAt(i);
            if (Character.isLetter(c)) hasLetter = true;
            else if (Character.isDigit(c)) hasDigit = true;
        }
        return hasLetter && hasDigit;
    }

    // Walk the whole tree (in-order) to see if an email is already taken.
    // Emails are case-insensitive for uniqueness.
    boolean emailExists(String email) {
        if (email == null) return false;
        return emailExistsRecursive(root, email.trim().toLowerCase());
    }

    private boolean emailExistsRecursive(AVLNode node, String emailLower) {
        if (node == null) return false;
        if (node.data.email != null
                && node.data.email.trim().toLowerCase().equals(emailLower)) {
            return true;
        }
        return emailExistsRecursive(node.left, emailLower)
            || emailExistsRecursive(node.right, emailLower);
    }

    // Swing adapter: load database user IDs into Yasir's original AVL index.
    public void importUser(int id, String email, String passwordHash) {
        root = insertRecursive(root, new User(id, email, passwordHash));
        if (id >= idCounter) idCounter = id + 1;
    }
    public boolean containsUserId(int id) { return searchRecursive(root, id) != null; }

    // --- REGISTER (INSERT) ---
    public void registerUser(String email, String password) {
        // Validation (no core logic changed: hashing + AVL insert still happen below).
        if (!isValidEmail(email)) {
            throw new RuntimeException("Invalid email format. Example: name@domain.com");
        }
        if (emailExists(email)) {
            throw new RuntimeException("An account with this email already exists.");
        }
        if (!isValidPassword(password)) {
            throw new RuntimeException("Password must be at least 6 characters and contain a letter and a digit.");
        }

        String hashedPass = hashPassword(password);
        int newId = idCounter++;
        User newUser = new User(newId, email.trim(), hashedPass);

        root = insertRecursive(root, newUser);
        System.out.println("SUCCESS: User registered with Serial ID: " + newId);
    }

    private AVLNode insertRecursive(AVLNode node, User user) {
        if (node == null) {
            return new AVLNode(user);
        }

        if (user.userId < node.data.userId) {
            node.left = insertRecursive(node.left, user);
        } else if (user.userId > node.data.userId) {
            node.right = insertRecursive(node.right, user);
        } else {
            throw new RuntimeException("User ID conflict occurred.");
        }

        updateHeight(node);
        int balance = getBalanceFactor(node);

        if (balance > 1 && user.userId < node.left.data.userId)
            return rotateRight(node);
        if (balance < -1 && user.userId > node.right.data.userId)
            return rotateLeft(node);
        if (balance > 1 && user.userId > node.left.data.userId) {
            node.left = rotateLeft(node.left);
            return rotateRight(node);
        }
        if (balance < -1 && user.userId < node.right.data.userId) {
            node.right = rotateRight(node.right);
            return rotateLeft(node);
        }

        return node;
    }

    // --- LOGIN (SEARCH) ---
    // Returns the User object on success; throws on failure.
    public User loginUser(int userId, String password) {
        User foundUser = searchRecursive(root, userId);

        if (foundUser == null) {
            throw new RuntimeException("User Serial ID " + userId + " not found.");
        }

        String inputHash = hashPassword(password);
        if (foundUser.passwordHash.equals(inputHash)) {
            System.out.println("SUCCESS: Login successful for " + foundUser.email);
            return foundUser;
        } else {
            throw new RuntimeException("Incorrect password.");
        }
    }

    private User searchRecursive(AVLNode node, int userId) {
        if (node == null) return null;

        if (userId == node.data.userId) return node.data;
        if (userId < node.data.userId) return searchRecursive(node.left, userId);
        return searchRecursive(node.right, userId);
    }

    // --- RESET PASSWORD (UPDATE) ---
    public void resetPassword(int userId, String newPassword) {
        // Validation: same password rules as registration.
        if (!isValidPassword(newPassword)) {
            throw new RuntimeException("Password must be at least 6 characters and contain a letter and a digit.");
        }

        User userToUpdate = searchRecursive(root, userId);

        if (userToUpdate != null) {
            root = deleteRecursive(root, userId);
            userToUpdate.passwordHash = hashPassword(newPassword);
            root = insertRecursive(root, userToUpdate);
            System.out.println("SUCCESS: Password reset for ID " + userId);
        } else {
            throw new RuntimeException("User Serial ID " + userId + " not found.");
        }
    }

    private AVLNode deleteRecursive(AVLNode node, int userId) {
        if (node == null) return node;

        if (userId < node.data.userId) {
            node.left = deleteRecursive(node.left, userId);
        } else if (userId > node.data.userId) {
            node.right = deleteRecursive(node.right, userId);
        } else {
            if (node.left == null) return node.right;
            if (node.right == null) return node.left;

            AVLNode successor = findMinNode(node.right);
            node.data = successor.data;
            node.right = deleteRecursive(node.right, successor.data.userId);
        }

        if (node == null) return node;

        updateHeight(node);
        int balance = getBalanceFactor(node);

        if (balance > 1 && getBalanceFactor(node.left) >= 0)
            return rotateRight(node);
        if (balance > 1 && getBalanceFactor(node.left) < 0) {
            node.left = rotateLeft(node.left);
            return rotateRight(node);
        }
        if (balance < -1 && getBalanceFactor(node.right) <= 0)
            return rotateLeft(node);
        if (balance < -1 && getBalanceFactor(node.right) > 0) {
            node.right = rotateRight(node.right);
            return rotateLeft(node);
        }

        return node;
    }

    private AVLNode findMinNode(AVLNode node) {
        AVLNode current = node;
        while (current.left != null) {
            current = current.left;
        }
        return current;
    }
}

// ==========================================
// 4. MAIN CLASS
// ==========================================
public class Authentication {

    // Variables moved here so user data persists across menu visits
    private AuthAVLTree authSystem = new AuthAVLTree();

    // --- SESSION STATE ---
    // A null sessionUserId means "not logged in". Only the Authentication
    // module writes these; every other module only reads them.
    private Integer sessionUserId = null;
    private String sessionEmail = null;

    /** True if a user is currently logged in. */
    public boolean isLoggedIn() {
        return sessionUserId != null;
    }

    /** Serial ID of the logged-in user, or -1 if nobody is logged in. */
    public int getLoggedInUserId() {
        return sessionUserId == null ? -1 : sessionUserId.intValue();
    }

    /** Email of the logged-in user, or null if nobody is logged in. */
    public String getLoggedInEmail() {
        return sessionEmail;
    }

    /** Clear the current session. */
    public void logout() {
        if (sessionUserId != null) {
            System.out.println("User " + sessionEmail + " logged out.");
        }
        sessionUserId = null;
        sessionEmail = null;
    }

    /** Convenience banner used by other modules before their menus. */
    public String sessionBanner() {
        if (sessionUserId == null) {
            return "[Session: Not logged in]";
        }
        return "[Session: " + sessionEmail + " (ID " + sessionUserId + ")]";
    }

    // Set to true once stdin reports end-of-input (e.g. Ctrl+D or a closed
    // pipe). Menus check this in their loop condition so the app exits
    // cleanly instead of spinning forever when input runs out.
    private static boolean inputExhausted = false;

    public static boolean isInputExhausted() {
        return inputExhausted;
    }

    /**
     * Read an integer safely from the given Scanner, line by line.
     * - On a non-integer line, the line is discarded and the caller-provided
     *   default is returned (this fixes the original infinite-loop bug where
     *   a bad token stayed in the buffer forever).
     * - On end-of-input, the shared inputExhausted flag is set and the
     *   default is returned so the caller's loop can exit cleanly.
     */
    public static int readInt(Scanner input, int defaultValue) {
        if (inputExhausted) return defaultValue;
        String line;
        try {
            line = input.nextLine();
        } catch (RuntimeException e) {
            // NoSuchElementException (EOF) lands here.
            inputExhausted = true;
            return defaultValue;
        }
        line = line.trim();
        if (line.isEmpty()) return defaultValue;
        try {
            return Integer.parseInt(line);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /**
     * Read a double safely from the given Scanner (see readInt).
     */
    public static double readDouble(Scanner input, double defaultValue) {
        if (inputExhausted) return defaultValue;
        String line;
        try {
            line = input.nextLine();
        } catch (RuntimeException e) {
            inputExhausted = true;
            return defaultValue;
        }
        line = line.trim();
        if (line.isEmpty()) return defaultValue;
        try {
            return Double.parseDouble(line);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    // Changed to runMenu and takes the Scanner from NexoraApp
    public void runMenu(Scanner input) {
        int choice = 0;

        System.out.println("=========================================");
        System.out.println("     NEXORA - AUTHENTICATION MODULE");
        System.out.println("=========================================");
        System.out.println(sessionBanner());

        do {
            System.out.print(
                "\n1. Register User" +
                "\n2. Login User" +
                "\n3. Reset Password" +
                "\n4. Logout" +
                "\n5. Back to Main Menu" +
                "\nEnter choice: "
            );

            choice = readInt(input, -1);

            if (choice == 1) {
                try {
                    System.out.print("Enter Email: ");
                    String email = input.nextLine();
                    System.out.print("Enter Password: ");
                    String password = input.nextLine();
                    authSystem.registerUser(email, password);
                } catch (RuntimeException e) {
                    System.out.println("ERROR: " + e.getMessage());
                }
            }
            else if (choice == 2) {
                try {
                    System.out.print("Enter your Serial ID (UserId): ");
                    int id = readInt(input, -1);
                    System.out.print("Enter Password: ");
                    String password = input.nextLine();
                    User loggedIn = authSystem.loginUser(id, password);
                    // Record the session so other modules can authorize.
                    sessionUserId = loggedIn.userId;
                    sessionEmail = loggedIn.email;
                    System.out.println(sessionBanner());
                } catch (RuntimeException e) {
                    System.out.println("ERROR: " + e.getMessage());
                }
            }
            else if (choice == 3) {
                try {
                    System.out.print("Enter your Serial ID (UserId): ");
                    int id = readInt(input, -1);
                    System.out.print("Enter New Password: ");
                    String newPassword = input.nextLine();
                    authSystem.resetPassword(id, newPassword);
                } catch (RuntimeException e) {
                    System.out.println("ERROR: " + e.getMessage());
                }
            }
            else if (choice == 4) {
                logout();
            }
            else if (choice == 5) {
                System.out.println("Returning to Main Menu...");
            }
            else {
                System.out.println("Please enter number between 1 to 5.");
            }
        } while(choice != 5 && !isInputExhausted());

        // Notice: NO input.close() here!
    }
}
