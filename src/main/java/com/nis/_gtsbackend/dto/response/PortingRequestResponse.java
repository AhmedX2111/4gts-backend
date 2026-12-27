package com.nis._gtsbackend.dto.response;

import com.nis._gtsbackend.enums.PortingStatus;

import java.time.Instant;

/**
 * Response representation of a porting request.
 */
public record PortingRequestResponse(
        Long id,
        String phoneNumber,
        String recipientOperator,
        String donorOperator,
        PortingStatus status,
        Instant createdAt,
        Instant updatedAt,
        Instant resolvedAt
) {
}
