package com.nis._gtsbackend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * Request payload to initiate a porting request for a single mobile number.
 */
public record CreatePortingRequest(
        @NotBlank(message = "Phone number is required")
        @Pattern(
                regexp = "^01[0-9]{9}$",
                message = "Phone number must be an 11-digit mobile number starting with 01"
        )
        String phoneNumber
) {
}
