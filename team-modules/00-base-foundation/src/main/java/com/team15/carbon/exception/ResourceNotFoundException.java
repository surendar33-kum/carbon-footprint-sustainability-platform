package com.team15.carbon.exception;

/**
 * Thrown when a requested domain entity cannot be located.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
