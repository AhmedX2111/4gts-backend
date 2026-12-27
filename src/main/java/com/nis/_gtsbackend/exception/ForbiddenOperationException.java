package com.nis._gtsbackend.exception;

/**
 * Thrown when an authenticated operator attempts an action it is not permitted to perform.
 */
public class ForbiddenOperationException extends RuntimeException {

    public ForbiddenOperationException(String message) {
        super(message);
    }
}
