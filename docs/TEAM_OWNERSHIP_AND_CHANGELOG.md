# Who built what, and exactly what changed

- **Yasir:** primary academic/DSA backend logic in `NexoraApp.java` and the six original Java modules. Source came from `NEOXRA_fixed.zip`.
- **Faqeer:** 13 proposed database table names from the team's original ERD design. Exact previously supplied SQL definitions were not available for independent verification here; the schema in this package was reconstructed and should be reviewed by Faqeer.
- **Bilal / integration:** Java Swing UI, JDBC wiring, custom course Hash Table, and MySQL schema integration.

Changes to Yasir's original source are limited to:
1. Authentication AVL: two methods `importUser` / `containsUserId` to index persistent database user IDs. Secure database account passwords use PBKDF2 rather than the prototype password hash.
2. Quiz AVL: duplicate student IDs update a single AVL node without incorrectly incrementing the node count; text-returning leaderboard method for GUI.
3. Additional adapter classes use the original package-private DSA classes without changing the MinHeap score formula or heap insertion/removal algorithms.
4. A new `CourseHashTable` uses an array of bucket heads **internally** and singly linked chains. This is the required custom Hash Table, distinct from a simple linear array search. The other original arrays remain for heap and QuickSort mechanics.

No changes are made to the separate earlier JavaFX GitHub repo.
