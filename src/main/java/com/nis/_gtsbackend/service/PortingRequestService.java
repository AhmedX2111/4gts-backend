package com.nis._gtsbackend.service;

import com.nis._gtsbackend.dto.request.CreatePortingRequest;
import com.nis._gtsbackend.dto.request.UpdatePortingStatusRequest;
import com.nis._gtsbackend.dto.response.PortingRequestResponse;
import com.nis._gtsbackend.entity.Operator;
import com.nis._gtsbackend.entity.PortedNumber;
import com.nis._gtsbackend.entity.PortingRequest;
import com.nis._gtsbackend.enums.PortingStatus;
import com.nis._gtsbackend.exception.DuplicatePendingRequestException;
import com.nis._gtsbackend.exception.ForbiddenOperationException;
import com.nis._gtsbackend.exception.InvalidPortingRequestException;
import com.nis._gtsbackend.exception.InvalidStatusTransitionException;
import com.nis._gtsbackend.exception.ResourceNotFoundException;
import com.nis._gtsbackend.mapper.PortingRequestMapper;
import com.nis._gtsbackend.repository.PortedNumberRepository;
import com.nis._gtsbackend.repository.PortingRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

/**
 * Core business logic for creating, viewing, resolving, and expiring MNP porting requests.
 */
@Service
@RequiredArgsConstructor
public class PortingRequestService {

    private final PortingRequestRepository portingRequestRepository;
    private final PortedNumberRepository portedNumberRepository;
    private final PhoneNumberService phoneNumberService;
    private final PortingRequestMapper portingRequestMapper;

    @Transactional
    public PortingRequestResponse createPortingRequest(CreatePortingRequest request, Operator recipient) {
        String phoneNumber = request.phoneNumber();

        if (portingRequestRepository.existsByPhoneNumberAndStatus(phoneNumber, PortingStatus.PENDING)) {
            throw new DuplicatePendingRequestException(
                    "Phone number '" + phoneNumber + "' already has a pending porting request"
            );
        }

        Operator donor;
        try {
            donor = phoneNumberService.resolveCurrentHolder(phoneNumber);
        } catch (ResourceNotFoundException ex) {
            throw new InvalidPortingRequestException(ex.getMessage());
        }

        if (donor.getId().equals(recipient.getId())) {
            throw new InvalidPortingRequestException(
                    "Phone number '" + phoneNumber + "' is already held by " + recipient.getName()
            );
        }

        PortingRequest portingRequest = PortingRequest.builder()
                .phoneNumber(phoneNumber)
                .recipient(recipient)
                .donor(donor)
                .status(PortingStatus.PENDING)
                .build();

        PortingRequest saved = portingRequestRepository.save(portingRequest);
        return portingRequestMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<PortingRequestResponse> getAllRequests(Operator currentOperator) {
        return portingRequestRepository
                .findAllVisibleToOperator(currentOperator.getId(), PortingStatus.ACCEPTED)
                .stream()
                .map(portingRequestMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public PortingRequestResponse getRequestById(Long id, Operator currentOperator) {
        PortingRequest request = findRequestOrThrow(id);

        boolean isParticipant = request.getRecipient().getId().equals(currentOperator.getId())
                || request.getDonor().getId().equals(currentOperator.getId());

        if (!isParticipant && request.getStatus() != PortingStatus.ACCEPTED) {
            throw new ForbiddenOperationException(
                    "You are not authorized to view this porting request"
            );
        }

        return portingRequestMapper.toResponse(request);
    }

    @Transactional
    public PortingRequestResponse updatePortingStatus(
            Long id, UpdatePortingStatusRequest request, Operator currentOperator) {

        PortingStatus targetStatus = request.status();
        if (targetStatus != PortingStatus.ACCEPTED && targetStatus != PortingStatus.REJECTED) {
            throw new InvalidPortingRequestException(
                    "Target status must be ACCEPTED or REJECTED"
            );
        }

        PortingRequest portingRequest = findRequestOrThrow(id);

        if (!portingRequest.getDonor().getId().equals(currentOperator.getId())) {
            throw new ForbiddenOperationException(
                    "Only the donor operator (" + portingRequest.getDonor().getName()
                            + ") can accept or reject this porting request"
            );
        }

        if (portingRequest.getStatus() != PortingStatus.PENDING) {
            throw new InvalidStatusTransitionException(
                    "Cannot change status of porting request in '" + portingRequest.getStatus() + "' state"
            );
        }

        Instant now = Instant.now();
        portingRequest.setStatus(targetStatus);
        portingRequest.setResolvedAt(now);

        if (targetStatus == PortingStatus.ACCEPTED) {
            recordPortedNumber(portingRequest, now);
        }

        PortingRequest saved = portingRequestRepository.save(portingRequest);
        return portingRequestMapper.toResponse(saved);
    }

    @Transactional
    public int cancelExpiredRequests(Duration timeout) {
        Instant now = Instant.now();
        Instant cutoff = now.minus(timeout);
        return portingRequestRepository.cancelExpiredPendingRequests(
                PortingStatus.PENDING,
                PortingStatus.CANCELED,
                cutoff,
                now
        );
    }

    private PortingRequest findRequestOrThrow(Long id) {
        return portingRequestRepository.findByIdWithOperators(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Porting request not found with id: " + id
                ));
    }

    private void recordPortedNumber(PortingRequest portingRequest, Instant portedAt) {
        String phoneNumber = portingRequest.getPhoneNumber();
        PortedNumber portedNumber = portedNumberRepository.findByPhoneNumberWithOperators(phoneNumber)
                .map(existing -> {
                    existing.setCurrentOperator(portingRequest.getRecipient());
                    existing.setPortedAt(portedAt);
                    return existing;
                })
                .orElseGet(() -> PortedNumber.builder()
                        .phoneNumber(phoneNumber)
                        .originalOperator(phoneNumberService.findOriginalOperator(phoneNumber))
                        .currentOperator(portingRequest.getRecipient())
                        .portedAt(portedAt)
                        .build());

        portedNumberRepository.save(portedNumber);
    }
}
