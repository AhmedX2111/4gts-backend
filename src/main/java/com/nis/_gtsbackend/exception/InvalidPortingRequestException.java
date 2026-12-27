package com.nis._gtsbackend.exception;

/**
 * Thrown when a porting request violates business validation rules.
 */
public class InvalidPortingRequestException extends RuntimeException {

    public InvalidPortingRequestException(String message) {
        super(message);
    }
}
