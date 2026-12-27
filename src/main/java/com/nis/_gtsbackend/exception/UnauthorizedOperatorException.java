package com.nis._gtsbackend.exception;

/**
 * Thrown when the 'organization' request header is missing or does not match a known operator.
 */
public class UnauthorizedOperatorException extends RuntimeException {

    public UnauthorizedOperatorException(String message) {
        super(message);
    }
}
