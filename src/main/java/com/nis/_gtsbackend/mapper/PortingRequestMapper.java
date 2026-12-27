package com.nis._gtsbackend.mapper;

import com.nis._gtsbackend.dto.response.PortingRequestResponse;
import com.nis._gtsbackend.entity.PortingRequest;
import org.springframework.stereotype.Component;

/**
 * Maps {@link PortingRequest} entities to API response DTOs.
 */
@Component
public class PortingRequestMapper {

    public PortingRequestResponse toResponse(PortingRequest request) {
        return new PortingRequestResponse(
                request.getId(),
                request.getPhoneNumber(),
                request.getRecipient().getName(),
                request.getDonor().getName(),
                request.getStatus(),
                request.getCreatedAt(),
                request.getUpdatedAt(),
                request.getResolvedAt()
        );
    }
}
