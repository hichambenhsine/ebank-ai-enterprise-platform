package org.glsid.creditrequestservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.glsid.creditrequestservice.dto.CreditRequestRequestDTO;
import org.glsid.creditrequestservice.dto.CreditRequestResponseDTO;
import org.glsid.creditrequestservice.entities.CreditRequest;
import org.glsid.creditrequestservice.enums.CreditStatus;
import org.glsid.creditrequestservice.exception.CreditRequestNotFoundException;
import org.glsid.creditrequestservice.mapper.CreditRequestMapper;
import org.glsid.creditrequestservice.repository.CreditRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    @Override
    public CreditRequestResponseDTO createCreditRequest(CreditRequestRequestDTO requestDTO) {
        CreditRequest creditRequest = creditRequestMapper.toCreditRequest(requestDTO);
        creditRequest.setStatus(CreditStatus.PENDING);

        CreditRequest savedRequest = creditRequestRepository.save(creditRequest);
        log.info("Created credit request with ID: {}", savedRequest.getId());

        return creditRequestMapper.fromCreditRequest(savedRequest);
    }

    @Override
    public CreditRequestResponseDTO getCreditRequestById(String id) {
        CreditRequest creditRequest = creditRequestRepository.findById(id)
                .orElseThrow(() -> new CreditRequestNotFoundException("Credit request not found with ID: " + id));

        return creditRequestMapper.fromCreditRequest(creditRequest);
    }

    @Override
    public List<CreditRequestResponseDTO> getAllCreditRequests() {
        return creditRequestRepository.findAll().stream()
                .map(creditRequestMapper::fromCreditRequest)
                .collect(Collectors.toList());
    }

    @Override
    public List<CreditRequestResponseDTO> getCreditRequestsByCustomer(Long customerId) {
        return creditRequestRepository.findByCustomerId(customerId).stream()
                .map(creditRequestMapper::fromCreditRequest)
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
        log.info("Credit request with ID: {} processed with status: {}", savedRequest.getId(), status);

        return creditRequestMapper.fromCreditRequest(savedRequest);
    }
}
