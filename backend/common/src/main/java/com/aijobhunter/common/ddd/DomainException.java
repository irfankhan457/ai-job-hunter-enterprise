package com.aijobhunter.common.ddd;

/**
 * Raised when a domain invariant is violated.
 * Mapped to HTTP 400 by the global exception handler.
 */
public class DomainException extends RuntimeException {

    public DomainException(String message) {
        super(message);
    }
}
