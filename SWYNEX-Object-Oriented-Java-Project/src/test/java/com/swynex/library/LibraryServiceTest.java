package com.swynex.library;

import com.swynex.library.exception.LibraryException;
import com.swynex.library.model.Book;
import com.swynex.library.model.BorrowRecord;
import com.swynex.library.model.Librarian;
import com.swynex.library.model.Member;
import com.swynex.library.model.User;
import com.swynex.library.service.LibraryService;
import com.swynex.library.util.FileManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LibraryServiceTest {

    @TempDir
    Path tempDir;

    private LibraryService service;

    @BeforeEach
    void setUp() throws LibraryException {
        service = new LibraryService(new FileManager(tempDir));
    }

    @Test
    void testBookCreationAndRetrieval() throws LibraryException {
        Book book = new Book("B101", "Effective Java", "Joshua Bloch", "Programming", 2);
        service.addBook(book);

        assertEquals(1, service.getAllBooks().size());
        Book saved = service.findBookById("b101");
        assertEquals("B101", saved.getBookId());
        assertEquals("Effective Java", saved.getTitle());
        assertEquals("Joshua Bloch", saved.getAuthor());
        assertEquals(2, saved.getTotalCopies());
        assertEquals(2, saved.getAvailableCopies());
        assertTrue(saved.isAvailable());
    }

    @Test
    void testMemberRegistrationAndSearch() throws LibraryException {
        Member member = new Member("M101", "Ananya Sharma", "ananya@example.com", "9876543210");
        service.registerMember(member);

        assertEquals(1, service.getAllMembers().size());
        Member found = service.searchMemberById("m101");
        assertEquals("Ananya Sharma", found.getName());
        assertEquals("Member", found.getRole());

        Member duplicate = new Member("M101", "Another User", "other@example.com", "9123456789");
        assertThrows(LibraryException.class, () -> service.registerMember(duplicate));
    }

    @Test
    void testBorrowAvailableBookUpdatesAvailabilityAndCreatesRecord() throws LibraryException {
        service.addBook(new Book("B201", "Clean Code", "Robert C. Martin", "Engineering", 1));
        service.registerMember(new Member("M201", "Rohan Verma", "rohan@example.com", "9876501234"));

        BorrowRecord record = service.borrowBook("M201", "B201", 10);

        assertNotNull(record);
        assertEquals("BORROWED", record.getStatus());
        assertEquals(LocalDate.now(), record.getBorrowDate());
        assertEquals(LocalDate.now().plusDays(10), record.getDueDate());

        Book book = service.findBookById("B201");
        assertEquals(0, book.getAvailableCopies());
        assertFalse(book.isAvailable());
        assertEquals(1, service.getBorrowedBooks().size());
        assertTrue(service.getAvailableBooks().isEmpty());
    }

    @Test
    void testPreventBorrowingUnavailableBook() throws LibraryException {
        service.addBook(new Book("B301", "Design Patterns", "Erich Gamma", "Architecture", 1));
        service.registerMember(new Member("M301", "Alice", "alice@example.com", "9876500001"));
        service.registerMember(new Member("M302", "Bob", "bob@example.com", "9876500002"));

        service.borrowBook("M301", "B301");

        LibraryException exception = assertThrows(LibraryException.class,
                () -> service.borrowBook("M302", "B301"));
        assertTrue(exception.getMessage().contains("unavailable"));
    }

    @Test
    void testReturnBookRestoresAvailabilityAndRecordsReturnDate() throws LibraryException {
        service.addBook(new Book("B401", "Java Concurrency", "Brian Goetz", "Java", 1));
        service.registerMember(new Member("M401", "Priya Nair", "priya@example.com", "9876509012"));

        service.borrowBook("M401", "B401");
        BorrowRecord returned = service.returnBook("M401", "B401");

        assertEquals("RETURNED", returned.getStatus());
        assertEquals(LocalDate.now(), returned.getReturnDate());

        Book book = service.findBookById("B401");
        assertTrue(book.isAvailable());
        assertEquals(1, book.getAvailableCopies());
        assertTrue(service.searchMemberById("M401").getBorrowedBookIds().isEmpty());
        assertTrue(service.getActiveBorrowRecords().isEmpty());
    }

    @Test
    void testInvalidInputsAndInvalidReturnRequests() throws LibraryException {
        // Invalid Book inputs
        assertThrows(LibraryException.class, () -> new Book("", "Title", "Author", "Tech", 1));
        assertThrows(LibraryException.class, () -> new Book("B500", "Title", "Author", "Tech", 0));

        // Invalid Member inputs
        assertThrows(LibraryException.class, () -> new Member("M500", "User", "invalid-email", "9876543210"));
        assertThrows(LibraryException.class, () -> new Member("M500", "User", "user@example.com", "123"));

        // Invalid search keyword
        assertThrows(LibraryException.class, () -> service.searchBook("   "));

        // Invalid borrow period & invalid return request
        service.addBook(new Book("B501", "Head First Java", "Kathy Sierra", "Java", 1));
        service.registerMember(new Member("M501", "Karan", "karan@example.com", "9876543211"));

        assertThrows(LibraryException.class, () -> service.borrowBook("M501", "B501", 0));
        assertThrows(LibraryException.class, () -> service.returnBook("M501", "B501"));
        assertThrows(LibraryException.class, () -> service.borrowBook("UNKNOWN", "B501"));
    }

    @Test
    void testUpdateSearchAndDeleteBookAndPersistence() throws LibraryException {
        service.addBook(new Book("B601", "Old Title", "Old Author", "General", 2));
        service.updateBook("B601", "Refactoring", "Martin Fowler", "Software Engineering", 3);

        List<Book> searchResults = service.searchBook("Fowler");
        assertEquals(1, searchResults.size());
        assertEquals("Refactoring", searchResults.get(0).getTitle());

        service.registerMember(new Member("M601", "Neha", "neha@example.com", "9988776655"));
        service.updateMember("M601", "Neha Kapoor", "neha.kapoor@example.com", "9988776600");
        service.borrowBook("M601", "B601");

        // Cannot delete a book while a copy is currently borrowed
        assertThrows(LibraryException.class, () -> service.deleteBook("B601"));

        // Reload from disk into a fresh service instance to verify persistence
        LibraryService reloaded = new LibraryService(new FileManager(tempDir));
        assertEquals("Refactoring", reloaded.findBookById("B601").getTitle());
        assertEquals(2, reloaded.findBookById("B601").getAvailableCopies());
        assertEquals("Neha Kapoor", reloaded.searchMemberById("M601").getName());
        assertEquals(1, reloaded.getBorrowingHistory().size());

        // Return and then delete successfully
        reloaded.returnBook("M601", "B601");
        reloaded.deleteBook("B601");
        assertTrue(reloaded.getAllBooks().isEmpty());
    }

    @Test
    void testRuntimePolymorphismWithUserReferences() throws LibraryException {
        User memberUser = new Member("M701", "Siddharth", "sid@example.com", "9876543219");
        User librarianUser = new Librarian("L701", "Arjun", "arjun@swynex.com", "9876543210", "EMP-01", "Main");

        assertEquals("Member", memberUser.getRole());
        assertEquals(3, memberUser.getMaxBorrowLimit());
        assertEquals(14, memberUser.getBorrowPeriodDays());

        assertEquals("Librarian", librarianUser.getRole());
        assertEquals(10, librarianUser.getMaxBorrowLimit());
        assertEquals(30, librarianUser.getBorrowPeriodDays());
    }

    @Test
    void testBorrowLimitDuplicateSameBookSearchVariantsAndDelimiterEscaping() throws LibraryException {
        service.addBook(new Book("B801", "Java | Edition 1", "Author One", "Java", 2));
        service.addBook(new Book("B802", "Spring Boot Guide", "Author Two", "Backend", 1));
        service.addBook(new Book("B803", "Algorithms", "Author Three", "CS", 1));
        service.addBook(new Book("B804", "Clean Architecture", "Author Four", "Architecture", 1));
        service.registerMember(new Member("M801", "Meera", "meera@example.com", "9876543299"));

        // Search by ID and by Title
        assertEquals(1, service.searchBook("B802").size());
        assertEquals(1, service.searchBook("Spring Boot").size());

        // Duplicate borrow of the same book by the same member even with 2 copies available
        service.borrowBook("M801", "B801");
        assertThrows(LibraryException.class, () -> service.borrowBook("M801", "B801"));

        // Reach max borrow limit of 3 books, then verify 4th book is rejected
        service.borrowBook("M801", "B802");
        service.borrowBook("M801", "B803");
        LibraryException limitEx = assertThrows(LibraryException.class, () -> service.borrowBook("M801", "B804"));
        assertTrue(limitEx.getMessage().contains("maximum limit"));

        // Verify pipe character in book title survives file persistence reload
        LibraryService reloaded = new LibraryService(new FileManager(tempDir));
        assertEquals("Java | Edition 1", reloaded.findBookById("B801").getTitle());
    }
}
