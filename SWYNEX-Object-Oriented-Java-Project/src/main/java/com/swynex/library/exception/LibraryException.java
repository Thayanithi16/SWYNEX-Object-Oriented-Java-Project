package com.swynex.library.exception;

/**
 * Custom checked exception used across the Library Management System
 * to report validation errors, missing entities, and invalid operations.
 */
public class LibraryException extends Exception {

    public LibraryException(String message) {
        super(message);
    }

    public LibraryException(String message, Throwable cause) {
        super(message, cause);
    }
}
