package com.nis._gtsbackend.service;

import com.nis._gtsbackend.dto.response.PhoneNumberResponse;
import com.nis._gtsbackend.entity.Operator;
import com.nis._gtsbackend.entity.PortedNumber;
import com.nis._gtsbackend.enums.PortingStatus;
import com.nis._gtsbackend.exception.ResourceNotFoundException;
import com.nis._gtsbackend.repository.OperatorRepository;
import com.nis._gtsbackend.repository.PortedNumberRepository;
import com.nis._gtsbackend.repository.PortingRequestRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PhoneNumberServiceTest {

    @Mock
    private OperatorRepository operatorRepository;

    @Mock
    private PortedNumberRepository portedNumberRepository;

    @Mock
    private PortingRequestRepository portingRequestRepository;

    private PhoneNumberService phoneNumberService;

    private Operator vodafone;
    private Operator orange;

    @BeforeEach
    void setUp() {
        phoneNumberService = new PhoneNumberService(
                operatorRepository, portedNumberRepository, portingRequestRepository);

        vodafone = Operator.builder().id(1L).name("Vodafone").organizationKey("vodafone")
                .rangeStart("01000000000").rangeEnd("01099999999").build();
        orange = Operator.builder().id(3L).name("Orange").organizationKey("orange")
                .rangeStart("01200000000").rangeEnd("01299999999").build();
    }

    @Test
    void getPhoneNumberStatus_returnsOriginalWhenNotPorted() {
        String phone = "01012345678";
        when(operatorRepository.findByPhoneNumberInRange(phone)).thenReturn(Optional.of(vodafone));
        when(portedNumberRepository.findByPhoneNumberWithOperators(phone)).thenReturn(Optional.empty());
        when(portingRequestRepository.existsByPhoneNumberAndStatus(phone, PortingStatus.PENDING)).thenReturn(false);

        PhoneNumberResponse response = phoneNumberService.getPhoneNumberStatus(phone);

        assertThat(response.ported()).isFalse();
        assertThat(response.status()).isEqualTo("ORIGINAL");
        assertThat(response.currentOperator()).isEqualTo("Vodafone");
        assertThat(response.originalOperator()).isEqualTo("Vodafone");
        assertThat(response.hasPendingRequest()).isFalse();
    }

    @Test
    void getPhoneNumberStatus_returnsPortedHolderWhenPorted() {
        String phone = "01012345678";
        PortedNumber ported = PortedNumber.builder()
                .id(1L).phoneNumber(phone)
                .originalOperator(vodafone)
                .currentOperator(orange)
                .portedAt(Instant.now())
                .build();

        when(operatorRepository.findByPhoneNumberInRange(phone)).thenReturn(Optional.of(vodafone));
        when(portedNumberRepository.findByPhoneNumberWithOperators(phone)).thenReturn(Optional.of(ported));
        when(portingRequestRepository.existsByPhoneNumberAndStatus(phone, PortingStatus.PENDING)).thenReturn(true);

        PhoneNumberResponse response = phoneNumberService.getPhoneNumberStatus(phone);

        assertThat(response.ported()).isTrue();
        assertThat(response.status()).isEqualTo("PORTED");
        assertThat(response.currentOperator()).isEqualTo("Orange");
        assertThat(response.originalOperator()).isEqualTo("Vodafone");
        assertThat(response.hasPendingRequest()).isTrue();
    }

    @Test
    void getPhoneNumberStatus_throwsWhenOutsideRanges() {
        String phone = "01512345678";
        when(operatorRepository.findByPhoneNumberInRange(phone)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> phoneNumberService.getPhoneNumberStatus(phone))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
