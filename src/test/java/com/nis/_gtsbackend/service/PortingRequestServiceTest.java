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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PortingRequestServiceTest {

    @Mock
    private PortingRequestRepository portingRequestRepository;

    @Mock
    private PortedNumberRepository portedNumberRepository;

    @Mock
    private PhoneNumberService phoneNumberService;

    private PortingRequestService portingRequestService;

    private Operator vodafone;
    private Operator orange;
    private Operator etisalat;

    @BeforeEach
    void setUp() {
        portingRequestService = new PortingRequestService(
                portingRequestRepository,
                portedNumberRepository,
                phoneNumberService,
                new PortingRequestMapper()
        );

        vodafone = Operator.builder().id(1L).name("Vodafone").organizationKey("vodafone")
                .rangeStart("01000000000").rangeEnd("01099999999").build();
        etisalat = Operator.builder().id(2L).name("Etisalat").organizationKey("etisalat")
                .rangeStart("01100000000").rangeEnd("01199999999").build();
        orange = Operator.builder().id(3L).name("Orange").organizationKey("orange")
                .rangeStart("01200000000").rangeEnd("01299999999").build();
    }

    @Test
    void createPortingRequest_succeedsWhenValid() {
        String phone = "01012345678";
        when(portingRequestRepository.existsByPhoneNumberAndStatus(phone, PortingStatus.PENDING)).thenReturn(false);
        when(phoneNumberService.resolveCurrentHolder(phone)).thenReturn(vodafone);
        when(portingRequestRepository.save(any(PortingRequest.class))).thenAnswer(inv -> {
            PortingRequest req = inv.getArgument(0);
            req.setId(10L);
            req.setCreatedAt(Instant.now());
            req.setUpdatedAt(Instant.now());
            return req;
        });

        PortingRequestResponse response = portingRequestService.createPortingRequest(
                new CreatePortingRequest(phone), orange);

        assertThat(response.id()).isEqualTo(10L);
        assertThat(response.phoneNumber()).isEqualTo(phone);
        assertThat(response.recipientOperator()).isEqualTo("Orange");
        assertThat(response.donorOperator()).isEqualTo("Vodafone");
        assertThat(response.status()).isEqualTo(PortingStatus.PENDING);
    }

    @Test
    void createPortingRequest_rejectsDuplicatePendingRequest() {
        String phone = "01012345678";
        when(portingRequestRepository.existsByPhoneNumberAndStatus(phone, PortingStatus.PENDING)).thenReturn(true);

        assertThatThrownBy(() -> portingRequestService.createPortingRequest(
                new CreatePortingRequest(phone), orange))
                .isInstanceOf(DuplicatePendingRequestException.class);
    }

    @Test
    void createPortingRequest_rejectsSameOperator() {
        String phone = "01012345678";
        when(portingRequestRepository.existsByPhoneNumberAndStatus(phone, PortingStatus.PENDING)).thenReturn(false);
        when(phoneNumberService.resolveCurrentHolder(phone)).thenReturn(vodafone);

        assertThatThrownBy(() -> portingRequestService.createPortingRequest(
                new CreatePortingRequest(phone), vodafone))
                .isInstanceOf(InvalidPortingRequestException.class);
    }

    @Test
    void createPortingRequest_rejectsUnknownRange() {
        String phone = "01512345678";
        when(portingRequestRepository.existsByPhoneNumberAndStatus(phone, PortingStatus.PENDING)).thenReturn(false);
        when(phoneNumberService.resolveCurrentHolder(phone)).thenThrow(new ResourceNotFoundException("Not found"));

        assertThatThrownBy(() -> portingRequestService.createPortingRequest(
                new CreatePortingRequest(phone), orange))
                .isInstanceOf(InvalidPortingRequestException.class);
    }

    @Test
    void updatePortingStatus_donorAccepts_updatesPortedNumbers() {
        PortingRequest pending = PortingRequest.builder()
                .id(1L).phoneNumber("01012345678")
                .recipient(orange).donor(vodafone)
                .status(PortingStatus.PENDING)
                .createdAt(Instant.now()).updatedAt(Instant.now())
                .build();

        when(portingRequestRepository.findByIdWithOperators(1L)).thenReturn(Optional.of(pending));
        when(portedNumberRepository.findByPhoneNumberWithOperators("01012345678")).thenReturn(Optional.empty());
        when(phoneNumberService.findOriginalOperator("01012345678")).thenReturn(vodafone);
        when(portingRequestRepository.save(any(PortingRequest.class))).thenAnswer(inv -> inv.getArgument(0));

        PortingRequestResponse response = portingRequestService.updatePortingStatus(
                1L, new UpdatePortingStatusRequest(PortingStatus.ACCEPTED), vodafone);

        assertThat(response.status()).isEqualTo(PortingStatus.ACCEPTED);
        assertThat(response.resolvedAt()).isNotNull();
        verify(portedNumberRepository).save(any(PortedNumber.class));
    }

    @Test
    void updatePortingStatus_nonDonorForbidden() {
        PortingRequest pending = PortingRequest.builder()
                .id(1L).phoneNumber("01012345678")
                .recipient(orange).donor(vodafone)
                .status(PortingStatus.PENDING)
                .build();

        when(portingRequestRepository.findByIdWithOperators(1L)).thenReturn(Optional.of(pending));

        assertThatThrownBy(() -> portingRequestService.updatePortingStatus(
                1L, new UpdatePortingStatusRequest(PortingStatus.ACCEPTED), orange))
                .isInstanceOf(ForbiddenOperationException.class);
        verify(portedNumberRepository, never()).save(any());
    }

    @Test
    void updatePortingStatus_nonPendingConflict() {
        PortingRequest canceled = PortingRequest.builder()
                .id(1L).phoneNumber("01012345678")
                .recipient(orange).donor(vodafone)
                .status(PortingStatus.CANCELED)
                .build();

        when(portingRequestRepository.findByIdWithOperators(1L)).thenReturn(Optional.of(canceled));

        assertThatThrownBy(() -> portingRequestService.updatePortingStatus(
                1L, new UpdatePortingStatusRequest(PortingStatus.REJECTED), vodafone))
                .isInstanceOf(InvalidStatusTransitionException.class);
    }

    @Test
    void getRequestById_thirdPartyCannotViewPending() {
        PortingRequest pending = PortingRequest.builder()
                .id(1L).phoneNumber("01012345678")
                .recipient(orange).donor(vodafone)
                .status(PortingStatus.PENDING)
                .build();

        when(portingRequestRepository.findByIdWithOperators(1L)).thenReturn(Optional.of(pending));

        assertThatThrownBy(() -> portingRequestService.getRequestById(1L, etisalat))
                .isInstanceOf(ForbiddenOperationException.class);
    }

    @Test
    void getRequestById_thirdPartyCanViewAccepted() {
        PortingRequest accepted = PortingRequest.builder()
                .id(1L).phoneNumber("01012345678")
                .recipient(orange).donor(vodafone)
                .status(PortingStatus.ACCEPTED)
                .createdAt(Instant.now()).updatedAt(Instant.now()).resolvedAt(Instant.now())
                .build();

        when(portingRequestRepository.findByIdWithOperators(1L)).thenReturn(Optional.of(accepted));

        PortingRequestResponse response = portingRequestService.getRequestById(1L, etisalat);
        assertThat(response.status()).isEqualTo(PortingStatus.ACCEPTED);
    }

    @Test
    void cancelExpiredRequests_delegatesToRepository() {
        when(portingRequestRepository.cancelExpiredPendingRequests(
                eq(PortingStatus.PENDING), eq(PortingStatus.CANCELED), any(Instant.class), any(Instant.class)))
                .thenReturn(3);

        int count = portingRequestService.cancelExpiredRequests(Duration.ofMinutes(2));
        assertThat(count).isEqualTo(3);
    }
}
