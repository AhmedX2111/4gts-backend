package com.nis._gtsbackend.controller;

import com.nis._gtsbackend.dto.request.CreatePortingRequest;
import com.nis._gtsbackend.dto.response.PortingRequestResponse;
import com.nis._gtsbackend.entity.Operator;
import com.nis._gtsbackend.enums.PortingStatus;
import com.nis._gtsbackend.exception.GlobalExceptionHandler;
import com.nis._gtsbackend.repository.OperatorRepository;
import com.nis._gtsbackend.security.OrganizationArgumentResolver;
import com.nis._gtsbackend.service.PortingRequestService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Instant;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class PortingRequestControllerTest {

    @Mock
    private PortingRequestService portingRequestService;

    @Mock
    private OperatorRepository operatorRepository;

    private MockMvc mockMvc;

    private Operator orange;

    @BeforeEach
    void setUp() {
        PortingRequestController controller = new PortingRequestController(portingRequestService);
        OrganizationArgumentResolver resolver = new OrganizationArgumentResolver(operatorRepository);

        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setCustomArgumentResolvers(resolver)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        orange = Operator.builder().id(3L).name("Orange").organizationKey("orange")
                .rangeStart("01200000000").rangeEnd("01299999999").build();
    }

    @Test
    void createPortingRequest_returns401WhenOrganizationHeaderMissing() throws Exception {
        mockMvc.perform(post("/api/v1/porting-requests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"phoneNumber\": \"01012345678\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void createPortingRequest_returns400WhenPhoneNumberInvalid() throws Exception {
        mockMvc.perform(post("/api/v1/porting-requests")
                        .header("organization", "orange")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"phoneNumber\": \"12345\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.phoneNumber").exists());
    }

    @Test
    void createPortingRequest_returns201WhenValid() throws Exception {
        when(operatorRepository.findByOrganizationKeyIgnoreCase("orange")).thenReturn(Optional.of(orange));
        when(portingRequestService.createPortingRequest(any(CreatePortingRequest.class), eq(orange)))
                .thenReturn(new PortingRequestResponse(
                        1L, "01012345678", "Orange", "Vodafone",
                        PortingStatus.PENDING, Instant.now(), Instant.now(), null
                ));

        mockMvc.perform(post("/api/v1/porting-requests")
                        .header("organization", "orange")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"phoneNumber\": \"01012345678\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.recipientOperator").value("Orange"))
                .andExpect(jsonPath("$.donorOperator").value("Vodafone"));
    }
}
