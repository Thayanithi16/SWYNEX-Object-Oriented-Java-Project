package com.swynex.library;

import com.swynex.library.exception.LibraryException;
import com.swynex.library.model.Book;
import com.swynex.library.model.BorrowRecord;
import com.swynex.library.model.Librarian;
import com.swynex.library.model.Member;
import com.swynex.library.model.User;
import com.swynex.library.service.LibraryOperations;
import com.swynex.library.service.LibraryService;

import java.util.List;
import java.util.Scanner;

/**
 * Console entry point for the SWYNEX Library Management System.
 *
 * <p>Demonstrates ABSTRACTION by interacting with {@link LibraryService} through the
 * {@link LibraryOperations} interface, and POLYMORPHISM by holding {@link Librarian}
 * and {@link Member} instances via {@link User} references.</p>
 */
public class Main {

    private static final String LINE = "==================================================";
    private static final String SUB_LINE = "--------------------------------------------------";

    private final Scanner scanner;
    private final LibraryOperations libraryOperations;
    private final LibraryService libraryService;
    private final User activeOperator;

    public Main() throws LibraryException {
        this.scanner = new Scanner(System.in);
        this.libraryService = new LibraryService();
        // Abstraction: reference typed to interface rather than concrete class
        this.libraryOperations = this.libraryService;
        // Polymorphism: parent User reference holding a Librarian child object
        this.activeOperator = new Librarian(
                "LIB01",
                "Arjun Mehta",
                "arjun.mehta@swynex.com",
                "9876543210",
                "EMP-101",
                "Central Catalog");
    }

    public static void main(String[] args) {
        try {
            Main app = new Main();
            app.run();
        } catch (LibraryException ex) {
            System.err.println("[FATAL] Unable to start Library Management System: " + ex.getMessage());
        }
    }

    public void run() {
        boolean running = true;
        try {
            while (running) {
                printMenu();
                int choice = readInt("Enter your choice: ");
                System.out.println();

                try {
                    switch (choice) {
                        case 1 -> handleAddBook();
                        case 2 -> handleViewBooks();
                        case 3 -> handleSearchBook();
                        case 4 -> handleUpdateBook();
                        case 5 -> handleDeleteBook();
                        case 6 -> handleRegisterMember();
                        case 7 -> handleViewMembers();
                        case 8 -> handleSearchMember();
                        case 9 -> handleUpdateMember();
                        case 10 -> handleBorrowBook();
                        case 11 -> handleReturnBook();
                        case 12 -> handleViewReports();
                        case 13 -> handlePolymorphismDemo();
                        case 14 -> {
                            System.out.println("Thank you for using SWYNEX Library Management System. Goodbye!");
                            running = false;
                        }
                        default -> System.out.println("[ERROR] Invalid choice. Please enter a number between 1 and 14.");
                    }
                } catch (LibraryException ex) {
                    System.out.println("[ERROR] " + ex.getMessage());
                }

                if (running) {
                    System.out.println();
                }
            }
        } catch (java.util.NoSuchElementException ex) {
            System.out.println("\n[INFO] Input stream closed. Exiting SWYNEX Library Management System.");
        } finally {
            scanner.close();
        }
    }

    private void printMenu() {
        System.out.println(LINE);
        System.out.println("          SWYNEX LIBRARY MANAGEMENT");
        System.out.println(LINE);
        System.out.println("Operator: " + activeOperator.getName()
                + " [" + activeOperator.getRole() + "]");
        System.out.println(SUB_LINE);
        System.out.println(" 1. Add Book");
        System.out.println(" 2. View Books (All / Available / Borrowed)");
        System.out.println(" 3. Search Book (by ID, Title, or Author)");
        System.out.println(" 4. Update Book");
        System.out.println(" 5. Delete Book");
        System.out.println(" 6. Register Member");
        System.out.println(" 7. View Members");
        System.out.println(" 8. Search Member by ID");
        System.out.println(" 9. Update Member");
        System.out.println("10. Borrow Book");
        System.out.println("11. Return Book");
        System.out.println("12. View Reports & Borrowing History");
        System.out.println("13. OOP Polymorphism Demo");
        System.out.println("14. Exit");
        System.out.println(SUB_LINE);
    }

    private void handleAddBook() throws LibraryException {
        System.out.println("--- Add New Book ---");
        String id = readText("Enter Book ID (e.g., B106): ");
        String title = readText("Enter Title: ");
        String author = readText("Enter Author: ");
        String category = readText("Enter Category: ");
        int copies = readInt("Enter Total Copies: ");

        Book book = new Book(id, title, author, category, copies);
        libraryOperations.addBook(book);
        System.out.println("[SUCCESS] Book added: " + book.getTitle() + " (" + book.getBookId() + ")");
    }

    private void handleViewBooks() {
        System.out.println("--- View Books ---");
        System.out.println("1. All Books");
        System.out.println("2. Available Books Only");
        System.out.println("3. Borrowed Books Only");
        int filter = readInt("Choose view (1-3): ");

        List<Book> booksToDisplay;
        String heading;
        switch (filter) {
            case 2 -> {
                booksToDisplay = libraryOperations.getAvailableBooks();
                heading = "Available Books";
            }
            case 3 -> {
                booksToDisplay = libraryOperations.getBorrowedBooks();
                heading = "Currently Borrowed Books";
            }
            case 1 -> {
                booksToDisplay = libraryOperations.getAllBooks();
                heading = "All Library Books";
            }
            default -> {
                System.out.println("[ERROR] Invalid view option.");
                return;
            }
        }

        printBookTable(heading, booksToDisplay);
    }

    private void handleSearchBook() throws LibraryException {
        System.out.println("--- Search Books ---");
        String keyword = readText("Enter Book ID, Title, or Author keyword: ");
        List<Book> results = libraryOperations.searchBook(keyword);
        printBookTable("Search Results for '" + keyword + "'", results);
    }

    private void handleUpdateBook() throws LibraryException {
        System.out.println("--- Update Book ---");
        String bookId = readText("Enter Book ID to update: ");
        Book existing = libraryOperations.findBookById(bookId);

        System.out.println("Current details: " + existing);
        System.out.println("(Press Enter to keep the current value)");

        String title = readOptionalText("New Title [" + existing.getTitle() + "]: ", existing.getTitle());
        String author = readOptionalText("New Author [" + existing.getAuthor() + "]: ", existing.getAuthor());
        String category = readOptionalText("New Category [" + existing.getCategory() + "]: ", existing.getCategory());
        int totalCopies = readOptionalInt(
                "New Total Copies [" + existing.getTotalCopies() + "]: ",
                existing.getTotalCopies());

        libraryOperations.updateBook(existing.getBookId(), title, author, category, totalCopies);
        System.out.println("[SUCCESS] Book '" + existing.getBookId() + "' updated successfully.");
    }

    private void handleDeleteBook() throws LibraryException {
        System.out.println("--- Delete Book ---");
        String bookId = readText("Enter Book ID to delete: ");
        Book book = libraryOperations.findBookById(bookId);
        System.out.println("Selected: " + book.getTitle() + " (" + book.getBookId() + ")");
        String confirm = readText("Are you sure you want to delete this book? (yes/no): ");
        if (!confirm.equalsIgnoreCase("yes") && !confirm.equalsIgnoreCase("y")) {
            System.out.println("[INFO] Deletion cancelled.");
            return;
        }
        libraryOperations.deleteBook(bookId);
        System.out.println("[SUCCESS] Book '" + book.getBookId() + "' deleted.");
    }

    private void handleRegisterMember() throws LibraryException {
        System.out.println("--- Register New Member ---");
        String memberId = readText("Enter Member ID (e.g., M104): ");
        String name = readText("Enter Full Name: ");
        String email = readText("Enter Email: ");
        String phone = readText("Enter Phone Number: ");

        Member member = new Member(memberId, name, email, phone);
        libraryOperations.registerMember(member);
        System.out.println("[SUCCESS] Member registered: " + member.getName() + " (" + member.getUserId() + ")");
    }

    private void handleViewMembers() {
        List<Member> members = libraryOperations.getAllMembers();
        System.out.println("--- Registered Members (" + members.size() + ") ---");
        if (members.isEmpty()) {
            System.out.println("No members registered yet.");
            return;
        }
        System.out.println("ID       | Name                 | Email                    | Phone          | Details");
        System.out.println("----------------------------------------------------------------------------------------------");
        for (Member member : members) {
            System.out.println(member);
        }
    }

    private void handleSearchMember() throws LibraryException {
        System.out.println("--- Search Member ---");
        String memberId = readText("Enter Member ID: ");
        Member member = libraryOperations.searchMemberById(memberId);
        System.out.println("Member Found:");
        System.out.println(member.getProfileSummary());
        if (!member.getBorrowedBookIds().isEmpty()) {
            System.out.println("Currently Borrowed Book IDs: " + String.join(", ", member.getBorrowedBookIds()));
        }
    }

    private void handleUpdateMember() throws LibraryException {
        System.out.println("--- Update Member ---");
        String memberId = readText("Enter Member ID to update: ");
        Member existing = libraryOperations.searchMemberById(memberId);

        System.out.println("Current details: " + existing.getProfileSummary());
        System.out.println("(Press Enter to keep the current value)");

        String name = readOptionalText("New Name [" + existing.getName() + "]: ", existing.getName());
        String email = readOptionalText("New Email [" + existing.getEmail() + "]: ", existing.getEmail());
        String phone = readOptionalText("New Phone [" + existing.getPhone() + "]: ", existing.getPhone());

        libraryOperations.updateMember(existing.getUserId(), name, email, phone);
        System.out.println("[SUCCESS] Member '" + existing.getUserId() + "' updated successfully.");
    }

    private void handleBorrowBook() throws LibraryException {
        System.out.println("--- Borrow Book ---");
        String memberId = readText("Enter Member ID: ");
        String bookId = readText("Enter Book ID: ");
        int days = readOptionalInt(
                "Enter Borrowing Period in days (press Enter for default "
                        + Member.DEFAULT_BORROW_PERIOD_DAYS + " days): ",
                Member.DEFAULT_BORROW_PERIOD_DAYS);

        BorrowRecord record = libraryOperations.borrowBook(memberId, bookId, days);
        System.out.println("[SUCCESS] Book borrowed successfully!");
        System.out.println("Transaction ID : " + record.getRecordId());
        System.out.println("Book           : " + record.getBookTitle() + " (" + record.getBookId() + ")");
        System.out.println("Member         : " + record.getMemberName() + " (" + record.getMemberId() + ")");
        System.out.println("Borrow Date    : " + record.getBorrowDate());
        System.out.println("Due Date       : " + record.getDueDate());
    }

    private void handleReturnBook() throws LibraryException {
        System.out.println("--- Return Book ---");
        String memberId = readText("Enter Member ID: ");
        String bookId = readText("Enter Book ID: ");

        BorrowRecord record = libraryOperations.returnBook(memberId, bookId);
        System.out.println("[SUCCESS] Book returned successfully!");
        System.out.println("Transaction ID : " + record.getRecordId());
        System.out.println("Book           : " + record.getBookTitle() + " (" + record.getBookId() + ")");
        System.out.println("Return Date    : " + record.getReturnDate());
    }

    private void handleViewReports() {
        List<Book> allBooks = libraryOperations.getAllBooks();
        List<Book> availableBooks = libraryOperations.getAvailableBooks();
        List<Book> borrowedBooks = libraryOperations.getBorrowedBooks();
        List<Member> members = libraryOperations.getAllMembers();
        List<BorrowRecord> history = libraryOperations.getBorrowingHistory();

        System.out.println(LINE);
        System.out.println("             LIBRARY SUMMARY REPORT");
        System.out.println(LINE);
        System.out.println("Total Book Titles       : " + allBooks.size());
        System.out.println("Total Book Copies       : " + libraryService.getTotalCopiesCount());
        System.out.println("Available Book Copies   : " + libraryService.getAvailableCopiesCount()
                + " (across " + availableBooks.size() + " titles)");
        System.out.println("Borrowed Book Copies    : " + libraryService.getBorrowedCopiesCount()
                + " (across " + borrowedBooks.size() + " titles)");
        System.out.println("Total Registered Members: " + members.size());
        System.out.println("Total Borrow Records    : " + history.size());

        System.out.println();
        printBookTable("Available Books", availableBooks);

        System.out.println();
        printBookTable("Borrowed Books", borrowedBooks);

        System.out.println();
        System.out.println("--- Borrowing History (" + history.size() + ") ---");
        if (history.isEmpty()) {
            System.out.println("No borrowing transactions recorded yet.");
        } else {
            for (BorrowRecord record : history) {
                System.out.println(record);
            }
        }
    }

    private void handlePolymorphismDemo() {
        System.out.println("--- Runtime Polymorphism Demonstration ---");
        System.out.println("Holding Librarian and Member objects using parent User references:\n");
        Librarian librarian = (Librarian) activeOperator;
        List<User> systemUsers = libraryService.getAllUsersPolymorphic(librarian);
        for (User user : systemUsers) {
            // Runtime polymorphism: JVM dispatches overridden getRole(), getMaxBorrowLimit(),
            // getBorrowPeriodDays(), and getRoleDetails() based on the actual object type.
            System.out.println(user.getProfileSummary());
        }
    }

    private void printBookTable(String heading, List<Book> books) {
        System.out.println("--- " + heading + " (" + books.size() + ") ---");
        if (books.isEmpty()) {
            System.out.println("No books found.");
            return;
        }
        System.out.println("ID       | Title                        | Author               | Category       | Copies (Avail/Total)");
        System.out.println("--------------------------------------------------------------------------------------------------------");
        for (Book book : books) {
            System.out.println(book);
        }
    }

    private String readText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("[ERROR] Input cannot be empty. Please try again.");
        }
    }

    private String readOptionalText(String prompt, String fallback) {
        System.out.print(prompt);
        String input = scanner.nextLine().trim();
        return input.isEmpty() ? fallback : input;
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException ex) {
                System.out.println("[ERROR] Please enter a valid integer.");
            }
        }
    }

    private int readOptionalInt(String prompt, int fallback) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                return fallback;
            }
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException ex) {
                System.out.println("[ERROR] Please enter a valid integer or press Enter to keep " + fallback + ".");
            }
        }
    }
}
