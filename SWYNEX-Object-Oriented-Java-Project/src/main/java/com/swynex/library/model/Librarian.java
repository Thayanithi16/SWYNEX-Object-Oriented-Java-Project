package com.swynex.library.model;

import com.swynex.library.exception.LibraryException;

/**
 * Represents a library staff librarian derived from {@link User}.
 *
 * <p>Demonstrates INHERITANCE and POLYMORPHISM: shares base user properties
 * while overriding role, borrowing allowance, and profile details differently
 * from {@link Member}.</p>
 */
public class Librarian extends User {

    public static final int LIBRARIAN_MAX_BORROW_LIMIT = 10;
    public static final int LIBRARIAN_BORROW_PERIOD_DAYS = 30;

    private String employeeCode;
    private String department;

    public Librarian(String userId, String name, String email, String phone,
                     String employeeCode, String department) throws LibraryException {
        super(userId, name, email, phone);
        setEmployeeCode(employeeCode);
        setDepartment(department);
    }

    public String getEmployeeCode() {
        return employeeCode;
    }

    public final void setEmployeeCode(String employeeCode) throws LibraryException {
        this.employeeCode = requireNonBlank(employeeCode, "Employee code").toUpperCase();
    }

    public String getDepartment() {
        return department;
    }

    public final void setDepartment(String department) throws LibraryException {
        this.department = requireNonBlank(department, "Department");
    }

    public boolean canManageInventory() {
        return true;
    }

    @Override
    public String getRole() {
        return "Librarian";
    }

    @Override
    public int getMaxBorrowLimit() {
        return LIBRARIAN_MAX_BORROW_LIMIT;
    }

    @Override
    public int getBorrowPeriodDays() {
        return LIBRARIAN_BORROW_PERIOD_DAYS;
    }

    @Override
    public String getRoleDetails() {
        return String.format("Employee Code: %s | Department: %s | Privileges: Catalog & Member Administration",
                employeeCode, department);
    }

    @Override
    public String toString() {
        return getProfileSummary();
    }
}
