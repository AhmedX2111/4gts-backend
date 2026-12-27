package com.nis._gtsbackend.service;

import com.nis._gtsbackend.dto.response.PhoneNumberResponse;
import com.nis._gtsbackend.entity.Operator;
import com.nis._gtsbackend.entity.PortedNumber;
import com.nis._gtsbackend.enums.PortingStatus;
import com.nis._gtsbackend.exception.ResourceNotFoundException;
import com.nis._gtsbackend.repository.OperatorRepository;
import com.nis._gtsbackend.repository.PortedNumberRepository;
import com.nis._gtsbackend.repository.PortingRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Service for querying phone number ownership and porting status.
 */
@Service
@RequiredArgsConstructor
public class PhoneNumberService {

    private final OperatorRepository operatorRepository;
    private final PortedNumberRepository portedNumberRepository;
    private final PortingRequestRepository portingRequestRepository;

    @Transactional(readOnly = true)
    public PhoneNumberResponse getPhoneNumberStatus(String phoneNumber) {
        Operator originalOperator = findOriginalOperator(phoneNumber);
        Optional<PortedNumber> portedNumber = portedNumberRepository.findByPhoneNumberWithOperators(phoneNumber);

        boolean isPorted = portedNumber.isPresent();
        Operator currentOperator = portedNumber
                .map(PortedNumber::getCurrentOperator)
                .orElse(originalOperator);
        boolean hasPendingRequest = portingRequestRepository.existsByPhoneNumberAndStatus(
                phoneNumber, PortingStatus.PENDING
        );

        String status = isPorted ? "PORTED" : "ORIGINAL";

        return new PhoneNumberResponse(
                phoneNumber,
                isPorted,
                status,
                currentOperator.getName(),
                originalOperator.getName(),
                hasPendingRequest
        );
    }

    @Transactional(readOnly = true)
    public Operator resolveCurrentHolder(String phoneNumber) {
        return portedNumberRepository.findByPhoneNumberWithOperators(phoneNumber)
                .map(PortedNumber::getCurrentOperator)
                .orElseGet(() -> findOriginalOperator(phoneNumber));
    }

    @Transactional(readOnly = true)
    public Operator findOriginalOperator(String phoneNumber) {
        return operatorRepository.findByPhoneNumberInRange(phoneNumber)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Phone number '" + phoneNumber + "' does not belong to any registered operator range"
                ));
    }
}
