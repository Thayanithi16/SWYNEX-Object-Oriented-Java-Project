# Library Management System – Java OOP Application

> **SWYNEX Technologies Internship – Task 2: Object-Oriented Java Project**

---

## 1. Project Overview

The **Library Management System** (`SWYNEX-Object-Oriented-Java-Project`) is a menu-driven, console-based Java application built with **Maven** and **JUnit 5**. It provides complete catalog, member, borrowing, return, and reporting workflows backed by UTF-8 file persistence so library records remain intact across restarts.

The project is architected specifically to demonstrate the four pillars of **Object-Oriented Programming (OOP)**—**Encapsulation**, **Inheritance**, **Abstraction**, and **Polymorphism**—using clean, modular, production-style Java code.

---

## 2. Problem Statement

Manual library record-keeping using spreadsheets or paper registers leads to common operational issues:
- Difficulty tracking real-time book availability and borrowed copy counts.
- Risk of issuing unavailable books or losing track of due dates.
- Lack of structured member records and borrowing history.
- Loss of data or inconsistent validation across updates.

This application solves these problems through a structured, validated Java OOP architecture with persistent storage and automated unit tests.

---

## 3. Objectives

- Build a real, working, menu-driven Library Management System in Java 17+.
- Apply all four core OOP concepts cleanly in a layered architecture (`model`, `service`, `exception`, `util`).
- Use Java Collections (`ArrayList`, `List`), custom exception handling (`LibraryException`), and file I/O (`FileManager`).
- Verify correctness, edge cases, and persistence using **JUnit 5** and **Maven**.

---

## 4. Technologies Used

- **Language:** Java 17 (compatible with Java 17+)
- **Build & Dependency Management:** Apache Maven (`pom.xml`)
- **Testing Framework:** JUnit 5 (`junit-jupiter` 5.11.4)
- **Core APIs:** Java Collections Framework (`ArrayList`, `List`), `java.nio.file`, `java.time.LocalDate`, `java.util.Scanner`
- **Persistence:** Text-based UTF-8 storage (`data/books.txt`, `data/members.txt`, `data/borrow_records.txt`)

---

## 5. Features

### Book Management
- Add new books with ID, title, author, category, and copy count.
- View all books, available books only, or borrowed books only.
- Search books by ID, title, or author (case-insensitive partial matching).
- Update existing book details while protecting borrowed copy counts.
- Delete books (preventing deletion while copies are actively borrowed).

### Member Management
- Register new library members with validated email and phone formats.
- View all registered members and their active loan counts.
- Search members by ID.
- Update member contact details.

### Book Borrowing & Returning
- Borrow available books with default (`14` days) or custom (`1–90` days) borrowing periods.
- Automatically prevent borrowing unavailable books, exceeding borrow limits (`3` books per member), or duplicate active borrows.
- Return borrowed books, automatically restoring availability and recording return dates.
- Reject invalid return requests (e.g., returning a book that was never borrowed or already returned).

### Reports & Persistence
- View library summary reports: total titles/copies, available copies, borrowed copies, total registered members, and full borrowing history.
- Automatically save and reload all books, members, and transaction records from the `data/` directory.

---

## 6. Project Folder Structure

```text
SWYNEX-Object-Oriented-Java-Project/
│
├── pom.xml
├── README.md
├── .gitignore
├── LICENSE
│
├── src/
│   ├── main/
│   │   └── java/
│   │       └── com/swynex/library/
│   │           ├── Main.java
│   │           ├── model/
│   │           │   ├── Book.java
│   │           │   ├── User.java
│   │           │   ├── Member.java
│   │           │   ├── Librarian.java
│   │           │   └── BorrowRecord.java
│   │           ├── service/
│   │           │   ├── LibraryOperations.java
│   │           │   └── LibraryService.java
│   │           ├── exception/
│   │           │   └── LibraryException.java
│   │           └── util/
│   │               └── FileManager.java
│   │
│   └── test/
│       └── java/
│           └── com/swynex/library/
│               └── LibraryServiceTest.java
│
└── data/
    ├── books.txt
    ├── members.txt
    └── borrow_records.txt
```

---

## 7. OOP Concepts Explained with Project Examples

### 1. Encapsulation
All fields in `Book`, `User`, `Member`, `Librarian`, and `BorrowRecord` are declared `private` and accessed through validated public getters and setters.
- **Class:** `com.swynex.library.model.Book`
- **Example:** `setTitle(String title)`, `setTotalCopies(int newTotalCopies)`, `borrowCopy()`, and `returnCopy()` validate state before mutating private fields (`availableCopies`, `totalCopies`), throwing `LibraryException` on invalid values.
- **Class:** `com.swynex.library.model.Member`
- **Example:** `getBorrowedBookIds()` returns `Collections.unmodifiableList(borrowedBookIds)` so external callers cannot bypass `addBorrowedBook()` or `removeBorrowedBook()` validation.

### 2. Inheritance
Common user attributes and validation logic are defined once in an abstract parent class and inherited by specialized subclasses.
- **Parent Class:** `com.swynex.library.model.User` (`userId`, `name`, `email`, `phone`, `setEmail()`, `setPhone()`, `getProfileSummary()`)
- **Child Classes:** `com.swynex.library.model.Member` and `com.swynex.library.model.Librarian` both extend `User` using `extends User` and `super(...)`, reusing all common validation and identity logic while adding subclass-specific attributes (`membershipDate`, `borrowedBookIds` vs. `employeeCode`, `department`).

### 3. Abstraction
Essential library operations are defined in an interface, hiding storage (`ArrayList`) and persistence (`FileManager`) details from the UI layer.
- **Interface:** `com.swynex.library.service.LibraryOperations` declares `addBook()`, `searchBook()`, `borrowBook()`, `returnBook()`, `registerMember()`, and more.
- **Implementation:** `com.swynex.library.service.LibraryService implements LibraryOperations` provides concrete business logic.
- **Caller:** `Main.java` interacts with the service through a `LibraryOperations` interface reference.
- Additionally, `User` declares abstract methods `getRole()`, `getMaxBorrowLimit()`, `getBorrowPeriodDays()`, and `getRoleDetails()`.

### 4. Polymorphism
Subclasses override parent methods to provide role-specific behavior resolved at runtime via parent `User` references.
- **Method Overriding:** `Member` overrides `getMaxBorrowLimit()` (`3` books) and `getBorrowPeriodDays()` (`14` days), while `Librarian` overrides them to `10` books and `30` days.
- **Runtime Polymorphism:** In `Main.java` and `LibraryService.getAllUsersPolymorphic()`, both `Librarian` and `Member` objects are held in a `List<User>` and invoked via `user.getProfileSummary()` and `user.getRole()`.
- **Method Overloading:** `LibraryOperations.borrowBook(String memberId, String bookId)` and `borrowBook(String memberId, String bookId, int borrowPeriodDays)`.

---

## 8. Installation Requirements

Ensure the following tools are installed on your machine:
- **Java Development Kit (JDK):** Version 17 or higher (`java -version`)
- **Apache Maven:** Version 3.8+ (`mvn -version`)
- **Git** (optional, for cloning the repository)

---

## 9. How to Run the Application

1. **Clone or open the project directory:**
   ```bash
   git clone https://github.com/Thayanithi16/SWYNEX-Object-Oriented-Java-Project.git
   cd SWYNEX-Object-Oriented-Java-Project
   ```

2. **Compile and package using Maven:**
   ```bash
   mvn clean package
   ```

3. **Run the application using the executable JAR:**
   ```bash
   java -jar target/SWYNEX-Object-Oriented-Java-Project-1.0.0.jar
   ```
   Or run directly via Maven:
   ```bash
   mvn exec:java
   ```

---

## 10. Sample Output

```text
==================================================
          SWYNEX LIBRARY MANAGEMENT
==================================================
Operator: Arjun Mehta [Librarian]
--------------------------------------------------
 1. Add Book
 2. View Books (All / Available / Borrowed)
 3. Search Book (by ID, Title, or Author)
 4. Update Book
 5. Delete Book
 6. Register Member
 7. View Members
 8. Search Member by ID
 9. Update Member
10. Borrow Book
11. Return Book
12. View Reports & Borrowing History
13. OOP Polymorphism Demo
14. Exit
--------------------------------------------------
Enter your choice: 10

--- Borrow Book ---
Enter Member ID: M104
Enter Book ID: B106
Enter Borrowing Period in days (press Enter for default 14 days): 7
[SUCCESS] Book borrowed successfully!
Transaction ID : TXN-001
Book           : Java Network Programming (B106)
Member         : Vikram Rao (M104)
Borrow Date    : 2026-12-01
Due Date       : 2026-12-08

Enter your choice: 13

--- Runtime Polymorphism Demonstration ---
Holding Librarian and Member objects using parent User references:

[Librarian] ID: LIB01 | Name: Arjun Mehta | Email: arjun.mehta@swynex.com | Phone: 9876543210 | Limit: 10 books (30 days) | Employee Code: EMP-101 | Department: Central Catalog | Privileges: Catalog & Member Administration
[Member] ID: M101 | Name: Ananya Sharma | Email: ananya.sharma@example.com | Phone: 9876501234 | Limit: 3 books (14 days) | Joined: 2026-01-10 | Borrowed: 0/3
```

---

## 11. Testing Instructions

Run the complete **JUnit 5** test suite using Maven:

```bash
mvn test
```

The test suite (`src/test/java/com/swynex/library/LibraryServiceTest.java`) verifies:
- Book creation, retrieval, updating, searching, and deletion
- Member registration, duplicate ID rejection, and profile updates
- Borrowing available books and creating borrowing records
- Preventing borrowing of unavailable books
- Returning borrowed books and restoring availability
- Handling invalid inputs and invalid return requests
- File persistence across service restarts (using isolated JUnit `@TempDir` directories)
- Runtime polymorphism through `User` references

---

## 12. Future Enhancements

- Overdue fine calculation based on `dueDate` vs. `returnDate`.
- Role-based login authentication for librarians and members.
- Export library reports to CSV or PDF.
- Database persistence using JDBC/SQLite or PostgreSQL.
- JavaFX or Spring Boot web interface.

---

## 13. Author

- **Name:** THAYANITHI K.R
- **Project:** SWYNEX Technologies Internship – Task 2 (Object-Oriented Java Project)
- **GitHub:** [https://github.com/Thayanithi16](https://github.com/Thayanithi16)
- **LinkedIn:** [https://www.linkedin.com/in/thayanithi-k-r-8942a3378/](https://www.linkedin.com/in/thayanithi-k-r-8942a3378/)
- **License:** [MIT License](LICENSE)
