package com.swynex.library.model;

import com.swynex.library.exception.LibraryException;

import java.time.LocalDate;

/**
 * Represents a single book borrowing and return transaction.
 */
public class BorrowRecord {

    public static final String STATUS_BORROWED = "BORROWED";
    public static final String STATUS_RETURNED = "RETURNED";

    private final String recordId;
    private final String bookId;
    private final String bookTitle;
    private final String memberId;
    private final String memberName;
    private final LocalDate borrowDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;
    private String status;

    public BorrowRecord(String recordId, String bookId, String bookTitle,
                        String memberId, String memberName,
                        LocalDate borrowDate, LocalDate dueDate) throws LibraryException {
        this(recordId, bookId, bookTitle, memberId, memberName, borrowDate, dueDate, null, STATUS_BORROWED);
    }

    public BorrowRecord(String recordId, String bookId, String bookTitle,
                        String memberId, String memberName,
                        LocalDate borrowDate, LocalDate dueDate,
                        LocalDate returnDate, String status) throws LibraryException {
        if (recordId == null || recordId.isBlank()) {
            throw new LibraryException("Record ID cannot be empty.");
        }
        if (bookId == null || bookId.isBlank()) {
            throw new LibraryException("Book ID cannot be empty.");
        }
        if (memberId == null || memberId.isBlank()) {
            throw new LibraryException("Member ID cannot be empty.");
        }
        if (borrowDate == null || dueDate == null) {
            throw new LibraryException("Borrow date and due date cannot be null.");
        }
        if (dueDate.isBefore(borrowDate)) {
            throw new LibraryException("Due date cannot be before borrow date.");
        }
        this.recordId = recordId.trim().toUpperCase();
        this.bookId = bookId.trim().toUpperCase();
        this.bookTitle = bookTitle != null ? bookTitle.trim() : "";
        this.memberId = memberId.trim().toUpperCase();
        this.memberName = memberName != null ? memberName.trim() : "";
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.status = STATUS_RETURNED.equalsIgnoreCase(status) ? STATUS_RETURNED : STATUS_BORROWED;
    }

    public String getRecordId() {
        return recordId;
    }

    public String getBookId() {
        return bookId;
    }

    public String getBookTitle() {
        return bookTitle;
    }

    public String getMemberId() {
        return memberId;
    }

    public String getMemberName() {
        return memberName;
    }

    public LocalDate getBorrowDate() {
        return borrowDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public String getStatus() {
        return status;
    }

    public boolean isReturned() {
        return STATUS_RETURNED.equals(status);
    }

    public void markReturned(LocalDate returnDate) throws LibraryException {
        if (isReturned()) {
            throw new LibraryException("Borrow record " + recordId + " is already marked as returned.");
        }
        if (returnDate == null) {
            throw new LibraryException("Return date cannot be null.");
        }
        this.returnDate = returnDate;
        this.status = STATUS_RETURNED;
    }

    @Override
    public String toString() {
        String returnInfo = returnDate != null ? returnDate.toString() : "-";
        return String.format("%-8s | Book: %-8s (%-22s) | Member: %-8s (%-16s) | Borrowed: %s | Due: %s | Returned: %-10s | %s",
                recordId,
                bookId,
                truncate(bookTitle, 22),
                memberId,
                truncate(memberName, 16),
                borrowDate,
                dueDate,
                returnInfo,
                status);
    }

    private static String truncate(String text, int maxLength) {
        if (text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength - 3) + "...";
    }
}
