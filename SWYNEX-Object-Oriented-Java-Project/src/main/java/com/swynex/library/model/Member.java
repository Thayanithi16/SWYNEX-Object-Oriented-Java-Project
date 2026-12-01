package com.swynex.library.model;

import com.swynex.library.exception.LibraryException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents a registered library member derived from {@link User}.
 *
 * <p>Demonstrates INHERITANCE, ENCAPSULATION, and POLYMORPHISM by extending
 * {@link User} and overriding role-specific borrowing rules.</p>
 */
public class Member extends User {

    public static final int DEFAULT_MAX_BORROW_LIMIT = 3;
    public static final int DEFAULT_BORROW_PERIOD_DAYS = 14;

    private LocalDate membershipDate;
    private final List<String> borrowedBookIds;

    public Member(String memberId, String name, String email, String phone) throws LibraryException {
        this(memberId, name, email, phone, LocalDate.now(), new ArrayList<>());
    }

    public Member(String memberId, String name, String email, String phone,
                  LocalDate membershipDate, List<String> borrowedBookIds) throws LibraryException {
        super(memberId, name, email, phone);
        setMembershipDate(membershipDate);
        this.borrowedBookIds = new ArrayList<>();
        if (borrowedBookIds != null) {
            for (String bookId : borrowedBookIds) {
                if (bookId != null && !bookId.isBlank()) {
                    this.borrowedBookIds.add(bookId.trim().toUpperCase());
                }
            }
        }
    }

    public LocalDate getMembershipDate() {
        return membershipDate;
    }

    public final void setMembershipDate(LocalDate membershipDate) throws LibraryException {
        if (membershipDate == null) {
            throw new LibraryException("Membership date cannot be null.");
        }
        this.membershipDate = membershipDate;
    }

    public List<String> getBorrowedBookIds() {
        return Collections.unmodifiableList(borrowedBookIds);
    }

    public boolean canBorrowMore() {
        return borrowedBookIds.size() < getMaxBorrowLimit();
    }

    public boolean hasBorrowedBook(String bookId) {
        if (bookId == null) {
            return false;
        }
        return borrowedBookIds.contains(bookId.trim().toUpperCase());
    }

    public void addBorrowedBook(String bookId) throws LibraryException {
        String normalizedId = requireNonBlank(bookId, "Book ID").toUpperCase();
        if (!canBorrowMore()) {
            throw new LibraryException("Member '" + getName() + "' has reached the maximum borrow limit of "
                    + getMaxBorrowLimit() + " books.");
        }
        if (borrowedBookIds.contains(normalizedId)) {
            throw new LibraryException("Member '" + getName() + "' has already borrowed book " + normalizedId + ".");
        }
        borrowedBookIds.add(normalizedId);
    }

    public void removeBorrowedBook(String bookId) throws LibraryException {
        String normalizedId = requireNonBlank(bookId, "Book ID").toUpperCase();
        if (!borrowedBookIds.remove(normalizedId)) {
            throw new LibraryException("Member '" + getName() + "' does not have book " + normalizedId + " borrowed.");
        }
    }

    @Override
    public String getRole() {
        return "Member";
    }

    @Override
    public int getMaxBorrowLimit() {
        return DEFAULT_MAX_BORROW_LIMIT;
    }

    @Override
    public int getBorrowPeriodDays() {
        return DEFAULT_BORROW_PERIOD_DAYS;
    }

    @Override
    public String getRoleDetails() {
        return String.format("Joined: %s | Borrowed: %d/%d",
                membershipDate, borrowedBookIds.size(), getMaxBorrowLimit());
    }

    @Override
    public String toString() {
        return String.format("%-8s | %-20s | %-24s | %-14s | Joined: %s | Active Loans: %d",
                getUserId(),
                getName(),
                getEmail(),
                getPhone(),
                membershipDate,
                borrowedBookIds.size());
    }
}
