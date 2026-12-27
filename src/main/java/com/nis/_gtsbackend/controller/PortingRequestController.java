package com.nis._gtsbackend.controller;

import com.nis._gtsbackend.dto.request.CreatePortingRequest;
import com.nis._gtsbackend.dto.request.UpdatePortingStatusRequest;
import com.nis._gtsbackend.dto.response.PortingRequestResponse;
import com.nis._gtsbackend.entity.Operator;
import com.nis._gtsbackend.security.CurrentOrganization;
import com.nis._gtsbackend.service.PortingRequestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST endpoints for submitting, viewing, and resolving MNP porting requests.
 */
@RestController
@RequestMapping("/api/v1/porting-requests")
@RequiredArgsConstructor
public class PortingRequestController {

    private final PortingRequestService portingRequestService;

    @PostMapping
    public ResponseEntity<PortingRequestResponse> createPortingRequest(
            @Valid @RequestBody CreatePortingRequest request,
            @CurrentOrganization Operator currentOperator) {
        PortingRequestResponse response = portingRequestService.createPortingRequest(request, currentOperator);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<PortingRequestResponse>> getAllRequests(
            @CurrentOrganization Operator currentOperator) {
        return ResponseEntity.ok(portingRequestService.getAllRequests(currentOperator));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PortingRequestResponse> getRequestById(
            @PathVariable Long id,
            @CurrentOrganization Operator currentOperator) {
        return ResponseEntity.ok(portingRequestService.getRequestById(id, currentOperator));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<PortingRequestResponse> updatePortingStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdatePortingStatusRequest request,
            @CurrentOrganization Operator currentOperator) {
        return ResponseEntity.ok(portingRequestService.updatePortingStatus(id, request, currentOperator));
    }
}
