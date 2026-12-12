package org.glsid.creditrequestservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.glsid.creditrequestservice.client.CustomerRestClient;
import org.glsid.creditrequestservice.dto.CreditRequestRequestDTO;
import org.glsid.creditrequestservice.dto.CreditRequestResponseDTO;
import org.glsid.creditrequestservice.entities.CreditRequest;
import org.glsid.creditrequestservice.enums.CreditStatus;
import org.glsid.creditrequestservice.event.CreditRequestCreatedEvent;
import org.glsid.creditrequestservice.event.CreditRequestDecidedEvent;
import org.glsid.creditrequestservice.exception.CreditRequestNotFoundException;
import org.glsid.creditrequestservice.mapper.CreditRequestMapper;
import org.glsid.creditrequestservice.producer.CreditEventProducer;
import org.glsid.creditrequestservice.repository.CreditRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service implementation containing credit request creation, retrieval, and decision workflows.
 */
@Service
@Transactional
@Slf4j
@RequiredArgsConstructor
public class CreditRequestServiceImpl implements CreditRequestService {

    private final CreditRequestRepository creditRequestRepository;
    private final CreditRequestMapper creditRequestMapper;
    private final CustomerRestClient customerRestClient;
    private final CreditEventProducer creditEventProducer;

    @Override
    public CreditRequestResponseDTO createCreditRequest(CreditRequestRequestDTO requestDTO) {
        customerRestClient.findCustomerById(requestDTO.getCustomerId());

        CreditRequest creditRequest = creditRequestMapper.toCreditRequest(requestDTO);
        creditRequest.setStatus(CreditStatus.PENDING);

        CreditRequest savedRequest = creditRequestRepository.save(creditRequest);

        CreditRequestCreatedEvent createdEvent = CreditRequestCreatedEvent.builder()
                .id(savedRequest.getId())
                .customerId(savedRequest.getCustomerId())
                .amount(savedRequest.getAmount())
                .durationMonths(savedRequest.getDurationMonths())
                .status(savedRequest.getStatus())
                .createdAt(savedRequest.getCreatedAt())
                .build();
        creditEventProducer.sendCreditRequestCreatedEvent(createdEvent);

        log.info("Created credit request with ID: {}", savedRequest.getId());

        return creditRequestMapper.fromCreditRequest(savedRequest);
    }

    @Override
    public CreditRequestResponseDTO getCreditRequestById(String id) {
        CreditRequest creditRequest = creditRequestRepository.findById(id)
                .orElseThrow(() -> new CreditRequestNotFoundException("Credit request not found with ID: " + id));

        return enrichWithCustomer(creditRequest);
    }

    @Override
    public List<CreditRequestResponseDTO> getAllCreditRequests() {
        return creditRequestRepository.findAll().stream()
                .map(this::enrichWithCustomer)
                .collect(Collectors.toList());
    }

    @Override
    public List<CreditRequestResponseDTO> getCreditRequestsByCustomer(Long customerId) {
        return creditRequestRepository.findByCustomerId(customerId).stream()
                .map(this::enrichWithCustomer)
                .collect(Collectors.toList());
    }

    @Override
    public CreditRequestResponseDTO processCreditRequestDecision(String id, CreditStatus status, String rejectionReason) {
        CreditRequest creditRequest = creditRequestRepository.findById(id)
                .orElseThrow(() -> new CreditRequestNotFoundException("Credit request not found with ID: " + id));

        creditRequest.setStatus(status);
        if (status == CreditStatus.REJECTED && rejectionReason != null) {
            creditRequest.setRejectionReason(rejectionReason);
        }

        CreditRequest savedRequest = creditRequestRepository.save(creditRequest);

        CreditRequestDecidedEvent decidedEvent = CreditRequestDecidedEvent.builder()
                .id(savedRequest.getId())
                .customerId(savedRequest.getCustomerId())
                .amount(savedRequest.getAmount())
                .status(savedRequest.getStatus())
                .rejectionReason(savedRequest.getRejectionReason())
                .decidedAt(LocalDateTime.now())
                .build();
        creditEventProducer.sendCreditRequestDecidedEvent(decidedEvent);

        log.info("Credit request with ID: {} processed with status: {}", savedRequest.getId(), status);

        return creditRequestMapper.fromCreditRequest(savedRequest);
    }

    /**
     * Maps a credit request and enriches it with remote customer details.
     *
     * @param creditRequest The persisted credit request.
     * @return Response DTO enriched with customer information.
     */
    private CreditRequestResponseDTO enrichWithCustomer(CreditRequest creditRequest) {
        CreditRequestResponseDTO responseDTO = creditRequestMapper.fromCreditRequest(creditRequest);
        responseDTO.setCustomer(customerRestClient.findCustomerById(creditRequest.getCustomerId()));
        return responseDTO;
    }
}
