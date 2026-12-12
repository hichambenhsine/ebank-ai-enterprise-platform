package org.glsid.creditrequestservice.service;

import org.glsid.creditrequestservice.client.CustomerRestClient;
import org.glsid.creditrequestservice.dto.CreditRequestRequestDTO;
import org.glsid.creditrequestservice.dto.CreditRequestResponseDTO;
import org.glsid.creditrequestservice.dto.CustomerDTO;
import org.glsid.creditrequestservice.entities.CreditRequest;
import org.glsid.creditrequestservice.enums.CreditStatus;
import org.glsid.creditrequestservice.event.CreditRequestCreatedEvent;
import org.glsid.creditrequestservice.event.CreditRequestDecidedEvent;
import org.glsid.creditrequestservice.exception.CreditRequestNotFoundException;
import org.glsid.creditrequestservice.mapper.CreditRequestMapper;
import org.glsid.creditrequestservice.producer.CreditEventProducer;
import org.glsid.creditrequestservice.repository.CreditRequestRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class CreditRequestServiceImplTest {

    @Mock
    private CreditRequestRepository creditRequestRepository;

    @Mock
    private CreditRequestMapper creditRequestMapper;

    @Mock
    private CustomerRestClient customerRestClient;

    @Mock
    private CreditEventProducer creditEventProducer;

    @InjectMocks
    private CreditRequestServiceImpl creditRequestService;

    private CreditRequest creditRequest;
    private CustomerDTO customer;
    private CreditRequestResponseDTO responseDTO;

    @BeforeEach
    void setUp() {
        creditRequest = CreditRequest.builder()
                .id("REQ-100")
                .customerId(1L)
                .amount(10000.0)
                .durationMonths(24)
                .status(CreditStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .build();

        customer = CustomerDTO.builder()
                .id(1L)
                .firstName("Mohamed")
                .lastName("Youssfi")
                .email("med@gmail.com")
                .build();

        responseDTO = CreditRequestResponseDTO.builder()
                .id("REQ-100")
                .customerId(1L)
                .amount(10000.0)
                .durationMonths(24)
                .status(CreditStatus.PENDING)
                .build();
    }

    @Test
    @DisplayName("Should create a credit request with PENDING status and publish a created event")
    void createCreditRequest_Success() {
        // Given
        CreditRequestRequestDTO requestDTO = CreditRequestRequestDTO.builder()
                .customerId(1L)
                .amount(10000.0)
                .durationMonths(24)
                .build();

        given(customerRestClient.findCustomerById(1L)).willReturn(customer);
        given(creditRequestMapper.toCreditRequest(requestDTO)).willReturn(creditRequest);
        given(creditRequestRepository.save(any(CreditRequest.class))).willReturn(creditRequest);
        given(creditRequestMapper.fromCreditRequest(creditRequest)).willReturn(responseDTO);

        // When
        CreditRequestResponseDTO result = creditRequestService.createCreditRequest(requestDTO);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo("REQ-100");

        ArgumentCaptor<CreditRequest> entityCaptor = ArgumentCaptor.forClass(CreditRequest.class);
        verify(creditRequestRepository).save(entityCaptor.capture());
        assertThat(entityCaptor.getValue().getStatus()).isEqualTo(CreditStatus.PENDING);

        ArgumentCaptor<CreditRequestCreatedEvent> eventCaptor =
                ArgumentCaptor.forClass(CreditRequestCreatedEvent.class);
        verify(creditEventProducer).sendCreditRequestCreatedEvent(eventCaptor.capture());
        assertThat(eventCaptor.getValue().getId()).isEqualTo("REQ-100");
        assertThat(eventCaptor.getValue().getCustomerId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("Should return an enriched DTO when the credit request exists")
    void getCreditRequestById_WhenFound_ShouldReturnEnrichedDTO() {
        // Given
        given(creditRequestRepository.findById("REQ-100")).willReturn(Optional.of(creditRequest));
        given(creditRequestMapper.fromCreditRequest(creditRequest)).willReturn(responseDTO);
        given(customerRestClient.findCustomerById(1L)).willReturn(customer);

        // When
        CreditRequestResponseDTO result = creditRequestService.getCreditRequestById("REQ-100");

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo("REQ-100");
        assertThat(result.getCustomer()).isNotNull();
        assertThat(result.getCustomer().getFirstName()).isEqualTo("Mohamed");
        assertThat(result.getCustomer().getLastName()).isEqualTo("Youssfi");

        verify(creditRequestRepository).findById("REQ-100");
        verify(customerRestClient).findCustomerById(1L);
    }

    @Test
    @DisplayName("Should throw CreditRequestNotFoundException when the credit request does not exist")
    void getCreditRequestById_WhenNotFound_ShouldThrowException() {
        // Given
        given(creditRequestRepository.findById("REQ-UNKNOWN")).willReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> creditRequestService.getCreditRequestById("REQ-UNKNOWN"))
                .isInstanceOf(CreditRequestNotFoundException.class)
                .hasMessageContaining("REQ-UNKNOWN");

        verify(creditRequestRepository).findById("REQ-UNKNOWN");
        verifyNoInteractions(creditRequestMapper, customerRestClient, creditEventProducer);
    }

    @Test
    @DisplayName("Should approve a credit request and publish a decided event")
    void processCreditRequestDecision_Approved() {
        // Given
        given(creditRequestRepository.findById("REQ-100")).willReturn(Optional.of(creditRequest));
        given(creditRequestRepository.save(any(CreditRequest.class))).willReturn(creditRequest);
        given(creditRequestMapper.fromCreditRequest(creditRequest)).willReturn(responseDTO);

        // When
        CreditRequestResponseDTO result =
                creditRequestService.processCreditRequestDecision("REQ-100", CreditStatus.APPROVED, null);

        // Then
        assertThat(result).isNotNull();
        assertThat(creditRequest.getStatus()).isEqualTo(CreditStatus.APPROVED);

        verify(creditRequestRepository).save(creditRequest);

        ArgumentCaptor<CreditRequestDecidedEvent> eventCaptor =
                ArgumentCaptor.forClass(CreditRequestDecidedEvent.class);
        verify(creditEventProducer).sendCreditRequestDecidedEvent(eventCaptor.capture());
        assertThat(eventCaptor.getValue().getId()).isEqualTo("REQ-100");
        assertThat(eventCaptor.getValue().getStatus()).isEqualTo(CreditStatus.APPROVED);
    }
}
