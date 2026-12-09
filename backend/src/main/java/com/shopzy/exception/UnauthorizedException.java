package com.shopzy.exception;

/**
 * Thrown when authentication credentials or tokens are invalid or expired.
 */
public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException(String message) {
        super(message);
    }
}
