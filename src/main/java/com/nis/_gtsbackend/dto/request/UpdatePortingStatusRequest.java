package com.nis._gtsbackend.dto.request;

import com.nis._gtsbackend.enums.PortingStatus;
import jakarta.validation.constraints.NotNull;

/**
 * Request payload for the donor operator to accept or reject a pending porting request.
 */
public record UpdatePortingStatusRequest(
        @NotNull(message = "Status is required")
        PortingStatus status
) {
}
