package com.nis._gtsbackend.exception;

/**
 * Thrown when a porting request is initiated for a phone number that already has a pending request.
 */
public class DuplicatePendingRequestException extends RuntimeException {

    public DuplicatePendingRequestException(String message) {
        super(message);
    }
}
