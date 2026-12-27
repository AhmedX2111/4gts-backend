package com.nis._gtsbackend.exception;

/**
 * Thrown when a requested entity (e.g., porting request or phone number range) cannot be found.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
