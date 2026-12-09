package com.shopzy.exception;

/**
 * Thrown when an operation conflicts with existing unique data (e.g., duplicate email).
 */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
