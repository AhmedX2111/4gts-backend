package com.nis._gtsbackend.controller;

import com.nis._gtsbackend.dto.response.PhoneNumberResponse;
import com.nis._gtsbackend.entity.Operator;
import com.nis._gtsbackend.security.CurrentOrganization;
import com.nis._gtsbackend.service.PhoneNumberService;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST endpoint for querying the current porting status and network holder of a mobile number.
 */
@RestController
@RequestMapping("/api/v1/phone-numbers")
@RequiredArgsConstructor
@Validated
public class PhoneNumberController {

    private final PhoneNumberService phoneNumberService;

    @GetMapping("/{phoneNumber}")
    public ResponseEntity<PhoneNumberResponse> getPhoneNumberStatus(
            @PathVariable
            @Pattern(regexp = "^01[0-9]{9}$", message = "Phone number must be an 11-digit mobile number starting with 01")
            String phoneNumber,
            @CurrentOrganization Operator currentOperator) {
        return ResponseEntity.ok(phoneNumberService.getPhoneNumberStatus(phoneNumber));
    }
}
