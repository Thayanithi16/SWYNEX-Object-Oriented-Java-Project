package com.swynex.library.service;

import com.swynex.library.exception.LibraryException;
import com.swynex.library.model.Book;
import com.swynex.library.model.BorrowRecord;
import com.swynex.library.model.Member;

import java.util.List;

/**
 * Defines the core library management contract.
 *
 * <p>Demonstrates ABSTRACTION: exposes essential library operations without
 * coupling callers to internal storage or persistence details.</p>
 */
public interface LibraryOperations {

    void addBook(Book book) throws LibraryException;

    List<Book> getAllBooks();

    List<Book> getAvailableBooks();

    List<Book> getBorrowedBooks();

    List<Book> searchBook(String keyword) throws LibraryException;

    Book findBookById(String bookId) throws LibraryException;

    void updateBook(String bookId, String title, String author, String category, int totalCopies)
            throws LibraryException;

    void deleteBook(String bookId) throws LibraryException;

    void registerMember(Member member) throws LibraryException;

    List<Member> getAllMembers();

    Member searchMemberById(String memberId) throws LibraryException;

    void updateMember(String memberId, String name, String email, String phone) throws LibraryException;

    BorrowRecord borrowBook(String memberId, String bookId) throws LibraryException;

    BorrowRecord borrowBook(String memberId, String bookId, int borrowPeriodDays) throws LibraryException;

    BorrowRecord returnBook(String memberId, String bookId) throws LibraryException;

    List<BorrowRecord> getBorrowingHistory();

    List<BorrowRecord> getActiveBorrowRecords();
}
