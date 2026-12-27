package com.nis._gtsbackend.dto.response;

/**
 * Response representation of a phone number's current MNP status and holding operator.
 */
public record PhoneNumberResponse(
        String phoneNumber,
        boolean ported,
        String status,
        String currentOperator,
        String originalOperator,
        boolean hasPendingRequest
) {
}
