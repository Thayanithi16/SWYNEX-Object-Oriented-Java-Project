package com.swynex.library.service;

import com.swynex.library.exception.LibraryException;
import com.swynex.library.model.Book;
import com.swynex.library.model.BorrowRecord;
import com.swynex.library.model.Librarian;
import com.swynex.library.model.Member;
import com.swynex.library.model.User;
import com.swynex.library.util.FileManager;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Implements {@link LibraryOperations} using {@link ArrayList} collections and
 * persistent storage through {@link FileManager}.
 */
public class LibraryService implements LibraryOperations {

    private static final int MAX_BORROW_DAYS = 90;

    private final ArrayList<Book> books;
    private final ArrayList<Member> members;
    private final ArrayList<BorrowRecord> borrowRecords;
    private final FileManager fileManager;

    public LibraryService() throws LibraryException {
        this(new FileManager());
    }

    public LibraryService(FileManager fileManager) throws LibraryException {
        if (fileManager == null) {
            throw new LibraryException("FileManager cannot be null.");
        }
        this.fileManager = fileManager;
        this.books = new ArrayList<>(fileManager.loadBooks());
        this.members = new ArrayList<>(fileManager.loadMembers());
        this.borrowRecords = new ArrayList<>(fileManager.loadBorrowRecords());
    }

    @Override
    public void addBook(Book book) throws LibraryException {
        if (book == null) {
            throw new LibraryException("Book cannot be null.");
        }
        if (findBookOptional(book.getBookId()) != null) {
            throw new LibraryException("A book with ID '" + book.getBookId() + "' already exists.");
        }
        books.add(book);
        fileManager.saveBooks(books);
    }

    @Override
    public List<Book> getAllBooks() {
        return Collections.unmodifiableList(books);
    }

    @Override
    public List<Book> getAvailableBooks() {
        List<Book> available = new ArrayList<>();
        for (Book book : books) {
            if (book.isAvailable()) {
                available.add(book);
            }
        }
        return available;
    }

    @Override
    public List<Book> getBorrowedBooks() {
        List<Book> borrowed = new ArrayList<>();
        for (Book book : books) {
            if (book.getBorrowedCopies() > 0) {
                borrowed.add(book);
            }
        }
        return borrowed;
    }

    @Override
    public List<Book> searchBook(String keyword) throws LibraryException {
        String normalized = requireNonBlank(keyword, "Search keyword").toLowerCase(Locale.ROOT);
        List<Book> matches = new ArrayList<>();
        for (Book book : books) {
            if (book.getBookId().toLowerCase(Locale.ROOT).contains(normalized)
                    || book.getTitle().toLowerCase(Locale.ROOT).contains(normalized)
                    || book.getAuthor().toLowerCase(Locale.ROOT).contains(normalized)) {
                matches.add(book);
            }
        }
        return matches;
    }

    @Override
    public Book findBookById(String bookId) throws LibraryException {
        String normalizedId = requireNonBlank(bookId, "Book ID").toUpperCase(Locale.ROOT);
        Book found = findBookOptional(normalizedId);
        if (found == null) {
            throw new LibraryException("Book with ID '" + normalizedId + "' was not found.");
        }
        return found;
    }

    @Override
    public void updateBook(String bookId, String title, String author, String category, int totalCopies)
            throws LibraryException {
        Book book = findBookById(bookId);
        book.setTitle(title);
        book.setAuthor(author);
        book.setCategory(category);
        book.setTotalCopies(totalCopies);
        fileManager.saveBooks(books);
    }

    @Override
    public void deleteBook(String bookId) throws LibraryException {
        Book book = findBookById(bookId);
        if (book.getBorrowedCopies() > 0) {
            throw new LibraryException("Cannot delete book '" + book.getTitle()
                    + "' while " + book.getBorrowedCopies() + " copy/copies are borrowed.");
        }
        books.remove(book);
        fileManager.saveBooks(books);
    }

    @Override
    public void registerMember(Member member) throws LibraryException {
        if (member == null) {
            throw new LibraryException("Member cannot be null.");
        }
        if (findMemberOptional(member.getUserId()) != null) {
            throw new LibraryException("A member with ID '" + member.getUserId() + "' is already registered.");
        }
        members.add(member);
        fileManager.saveMembers(members);
    }

    @Override
    public List<Member> getAllMembers() {
        return Collections.unmodifiableList(members);
    }

    @Override
    public Member searchMemberById(String memberId) throws LibraryException {
        String normalizedId = requireNonBlank(memberId, "Member ID").toUpperCase(Locale.ROOT);
        Member found = findMemberOptional(normalizedId);
        if (found == null) {
            throw new LibraryException("Member with ID '" + normalizedId + "' was not found.");
        }
        return found;
    }

    @Override
    public void updateMember(String memberId, String name, String email, String phone) throws LibraryException {
        Member member = searchMemberById(memberId);
        member.setName(name);
        member.setEmail(email);
        member.setPhone(phone);
        fileManager.saveMembers(members);
    }

    @Override
    public BorrowRecord borrowBook(String memberId, String bookId) throws LibraryException {
        Member member = searchMemberById(memberId);
        return borrowBook(memberId, bookId, member.getBorrowPeriodDays());
    }

    @Override
    public BorrowRecord borrowBook(String memberId, String bookId, int borrowPeriodDays) throws LibraryException {
        if (borrowPeriodDays <= 0 || borrowPeriodDays > MAX_BORROW_DAYS) {
            throw new LibraryException("Borrowing period must be between 1 and " + MAX_BORROW_DAYS + " days.");
        }
        Member member = searchMemberById(memberId);
        Book book = findBookById(bookId);

        if (!book.isAvailable()) {
            throw new LibraryException("Book '" + book.getTitle() + "' (" + book.getBookId()
                    + ") is currently unavailable for borrowing.");
        }
        if (!member.canBorrowMore()) {
            throw new LibraryException("Member '" + member.getName() + "' has reached the maximum limit of "
                    + member.getMaxBorrowLimit() + " borrowed books.");
        }
        if (member.hasBorrowedBook(book.getBookId())) {
            throw new LibraryException("Member '" + member.getName() + "' has already borrowed '"
                    + book.getTitle() + "'.");
        }

        LocalDate borrowDate = LocalDate.now();
        LocalDate dueDate = borrowDate.plusDays(borrowPeriodDays);
        BorrowRecord record = new BorrowRecord(
                generateNextRecordId(),
                book.getBookId(),
                book.getTitle(),
                member.getUserId(),
                member.getName(),
                borrowDate,
                dueDate);

        book.borrowCopy();
        member.addBorrowedBook(book.getBookId());
        borrowRecords.add(record);

        persistAll();
        return record;
    }

    @Override
    public BorrowRecord returnBook(String memberId, String bookId) throws LibraryException {
        Member member = searchMemberById(memberId);
        Book book = findBookById(bookId);

        BorrowRecord activeRecord = findActiveBorrowRecord(member.getUserId(), book.getBookId());
        if (activeRecord == null) {
            throw new LibraryException("Invalid return request: Member '" + member.getUserId()
                    + "' has no active borrowing record for book '" + book.getBookId() + "'.");
        }

        activeRecord.markReturned(LocalDate.now());
        book.returnCopy();
        member.removeBorrowedBook(book.getBookId());

        persistAll();
        return activeRecord;
    }

    @Override
    public List<BorrowRecord> getBorrowingHistory() {
        return Collections.unmodifiableList(borrowRecords);
    }

    @Override
    public List<BorrowRecord> getActiveBorrowRecords() {
        List<BorrowRecord> active = new ArrayList<>();
        for (BorrowRecord record : borrowRecords) {
            if (!record.isReturned()) {
                active.add(record);
            }
        }
        return active;
    }

    public int getTotalCopiesCount() {
        int total = 0;
        for (Book book : books) {
            total += book.getTotalCopies();
        }
        return total;
    }

    public int getAvailableCopiesCount() {
        int available = 0;
        for (Book book : books) {
            available += book.getAvailableCopies();
        }
        return available;
    }

    public int getBorrowedCopiesCount() {
        int borrowed = 0;
        for (Book book : books) {
            borrowed += book.getBorrowedCopies();
        }
        return borrowed;
    }

    /**
     * Collects both a {@link Librarian} and all {@link Member} instances as parent
     * {@link User} references to demonstrate runtime polymorphism.
     */
    public List<User> getAllUsersPolymorphic(Librarian activeLibrarian) {
        List<User> users = new ArrayList<>();
        if (activeLibrarian != null) {
            users.add(activeLibrarian);
        }
        users.addAll(members);
        return users;
    }

    private void persistAll() throws LibraryException {
        fileManager.saveBooks(books);
        fileManager.saveMembers(members);
        fileManager.saveBorrowRecords(borrowRecords);
    }

    private Book findBookOptional(String normalizedBookId) {
        for (Book book : books) {
            if (book.getBookId().equalsIgnoreCase(normalizedBookId)) {
                return book;
            }
        }
        return null;
    }

    private Member findMemberOptional(String normalizedMemberId) {
        for (Member member : members) {
            if (member.getUserId().equalsIgnoreCase(normalizedMemberId)) {
                return member;
            }
        }
        return null;
    }

    private BorrowRecord findActiveBorrowRecord(String memberId, String bookId) {
        for (BorrowRecord record : borrowRecords) {
            if (!record.isReturned()
                    && record.getMemberId().equalsIgnoreCase(memberId)
                    && record.getBookId().equalsIgnoreCase(bookId)) {
                return record;
            }
        }
        return null;
    }

    private String generateNextRecordId() {
        int maxNumber = 0;
        for (BorrowRecord record : borrowRecords) {
            String id = record.getRecordId();
            if (id.startsWith("TXN-")) {
                try {
                    int num = Integer.parseInt(id.substring(4));
                    if (num > maxNumber) {
                        maxNumber = num;
                    }
                } catch (NumberFormatException ignored) {
                    // Ignore non-numeric suffixes
                }
            }
        }
        return String.format("TXN-%03d", maxNumber + 1);
    }

    private static String requireNonBlank(String value, String fieldName) throws LibraryException {
        if (value == null || value.trim().isEmpty()) {
            throw new LibraryException(fieldName + " cannot be empty.");
        }
        return value.trim();
    }
}
