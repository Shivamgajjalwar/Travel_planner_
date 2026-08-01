package com.travelplanner.exception;

/**
 * Thrown when an operation would create a resource that already exists.
 */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
