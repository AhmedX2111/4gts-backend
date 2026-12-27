package com.nis._gtsbackend.exception;

/**
 * Thrown when attempting to transition a porting request from a non-pending state.
 */
public class InvalidStatusTransitionException extends RuntimeException {

    public InvalidStatusTransitionException(String message) {
        super(message);
    }
}
