package com.swynex.library.model;

import com.swynex.library.exception.LibraryException;

import java.util.Objects;

/**
 * Represents a book in the library catalog.
 *
 * <p>Demonstrates ENCAPSULATION: all fields are private and can only be read
 * or modified through validated public getters and setters.</p>
 */
public class Book {

    private String bookId;
    private String title;
    private String author;
    private String category;
    private int totalCopies;
    private int availableCopies;

    /**
     * Creates a new book with all copies initially available.
     */
    public Book(String bookId, String title, String author, String category, int totalCopies)
            throws LibraryException {
        this(bookId, title, author, category, totalCopies, totalCopies);
    }

    /**
     * Creates a book with explicit total and available copy counts (used when loading persisted data).
     */
    public Book(String bookId, String title, String author, String category, int totalCopies, int availableCopies)
            throws LibraryException {
        setBookId(bookId);
        setTitle(title);
        setAuthor(author);
        setCategory(category);
        if (totalCopies <= 0) {
            throw new LibraryException("Total copies must be greater than zero.");
        }
        if (availableCopies < 0 || availableCopies > totalCopies) {
            throw new LibraryException("Available copies must be between 0 and total copies (" + totalCopies + ").");
        }
        this.totalCopies = totalCopies;
        this.availableCopies = availableCopies;
    }

    public String getBookId() {
        return bookId;
    }

    public final void setBookId(String bookId) throws LibraryException {
        this.bookId = requireNonBlank(bookId, "Book ID").toUpperCase();
    }

    public String getTitle() {
        return title;
    }

    public final void setTitle(String title) throws LibraryException {
        this.title = requireNonBlank(title, "Book title");
    }

    public String getAuthor() {
        return author;
    }

    public final void setAuthor(String author) throws LibraryException {
        this.author = requireNonBlank(author, "Author name");
    }

    public String getCategory() {
        return category;
    }

    public final void setCategory(String category) throws LibraryException {
        this.category = requireNonBlank(category, "Category");
    }

    public int getTotalCopies() {
        return totalCopies;
    }

    /**
     * Updates total copies while preserving the currently borrowed copy count.
     */
    public void setTotalCopies(int newTotalCopies) throws LibraryException {
        if (newTotalCopies <= 0) {
            throw new LibraryException("Total copies must be greater than zero.");
        }
        int borrowedCopies = getBorrowedCopies();
        if (newTotalCopies < borrowedCopies) {
            throw new LibraryException(
                    "Cannot reduce total copies to " + newTotalCopies
                            + " because " + borrowedCopies + " copy/copies are currently borrowed.");
        }
        this.totalCopies = newTotalCopies;
        this.availableCopies = newTotalCopies - borrowedCopies;
    }

    public int getAvailableCopies() {
        return availableCopies;
    }

    public void setAvailableCopies(int availableCopies) throws LibraryException {
        if (availableCopies < 0 || availableCopies > totalCopies) {
            throw new LibraryException("Available copies must be between 0 and " + totalCopies + ".");
        }
        this.availableCopies = availableCopies;
    }

    public int getBorrowedCopies() {
        return totalCopies - availableCopies;
    }

    public boolean isAvailable() {
        return availableCopies > 0;
    }

    /**
     * Marks one copy as borrowed if available.
     */
    public void borrowCopy() throws LibraryException {
        if (!isAvailable()) {
            throw new LibraryException("Book '" + title + "' (" + bookId + ") is currently unavailable.");
        }
        availableCopies--;
    }

    /**
     * Marks one borrowed copy as returned.
     */
    public void returnCopy() throws LibraryException {
        if (availableCopies >= totalCopies) {
            throw new LibraryException("All copies of book '" + title + "' (" + bookId + ") are already in the library.");
        }
        availableCopies++;
    }

    private static String requireNonBlank(String value, String fieldName) throws LibraryException {
        if (value == null || value.trim().isEmpty()) {
            throw new LibraryException(fieldName + " cannot be empty.");
        }
        return value.trim();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Book other)) {
            return false;
        }
        return Objects.equals(bookId, other.bookId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(bookId);
    }

    @Override
    public String toString() {
        return String.format("%-8s | %-28s | %-20s | %-14s | %d/%d (%s)",
                bookId,
                truncate(title, 28),
                truncate(author, 20),
                truncate(category, 14),
                availableCopies,
                totalCopies,
                isAvailable() ? "Available" : "Borrowed");
    }

    private static String truncate(String text, int maxLength) {
        if (text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength - 3) + "...";
    }
}
