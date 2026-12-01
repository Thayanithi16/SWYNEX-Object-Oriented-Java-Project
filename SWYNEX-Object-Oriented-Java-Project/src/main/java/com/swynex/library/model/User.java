package com.swynex.library.model;

import com.swynex.library.exception.LibraryException;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Abstract base class representing a library system user.
 *
 * <p>Demonstrates INHERITANCE and ABSTRACTION: common attributes and validation
 * are shared here, while role-specific behavior is defined as abstract methods
 * for subclasses ({@link Member} and {@link Librarian}) to override.</p>
 */
public abstract class User {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private String userId;
    private String name;
    private String email;
    private String phone;

    protected User(String userId, String name, String email, String phone) throws LibraryException {
        setUserId(userId);
        setName(name);
        setEmail(email);
        setPhone(phone);
    }

    public String getUserId() {
        return userId;
    }

    public final void setUserId(String userId) throws LibraryException {
        this.userId = requireNonBlank(userId, "User ID").toUpperCase();
    }

    public String getName() {
        return name;
    }

    public final void setName(String name) throws LibraryException {
        this.name = requireNonBlank(name, "Name");
    }

    public String getEmail() {
        return email;
    }

    public final void setEmail(String email) throws LibraryException {
        String trimmed = requireNonBlank(email, "Email");
        if (!EMAIL_PATTERN.matcher(trimmed).matches()) {
            throw new LibraryException("Invalid email format: '" + trimmed + "'.");
        }
        this.email = trimmed;
    }

    public String getPhone() {
        return phone;
    }

    public final void setPhone(String phone) throws LibraryException {
        String trimmed = requireNonBlank(phone, "Phone number");
        String digitsOnly = trimmed.replaceAll("[^0-9]", "");
        if (digitsOnly.length() < 7 || digitsOnly.length() > 15) {
            throw new LibraryException("Phone number must contain between 7 and 15 digits.");
        }
        this.phone = trimmed;
    }

    /**
     * Returns the display role name of the user (overridden by subclasses).
     */
    public abstract String getRole();

    /**
     * Returns the maximum number of books this user type can borrow simultaneously.
     */
    public abstract int getMaxBorrowLimit();

    /**
     * Returns the default borrowing duration in days for this user type.
     */
    public abstract int getBorrowPeriodDays();

    /**
     * Returns role-specific details for polymorphic profile rendering.
     */
    public abstract String getRoleDetails();

    /**
     * Builds a formatted profile summary using runtime polymorphism.
     */
    public String getProfileSummary() {
        return String.format("[%s] ID: %s | Name: %s | Email: %s | Phone: %s | Limit: %d books (%d days) | %s",
                getRole(), userId, name, email, phone, getMaxBorrowLimit(), getBorrowPeriodDays(), getRoleDetails());
    }

    protected static String requireNonBlank(String value, String fieldName) throws LibraryException {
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
        if (!(obj instanceof User other)) {
            return false;
        }
        return Objects.equals(userId, other.userId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId);
    }
}
