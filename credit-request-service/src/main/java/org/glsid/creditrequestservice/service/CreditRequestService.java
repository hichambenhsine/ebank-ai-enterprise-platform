package org.glsid.creditrequestservice.service;

import org.glsid.creditrequestservice.dto.CreditRequestRequestDTO;
import org.glsid.creditrequestservice.dto.CreditRequestResponseDTO;
import org.glsid.creditrequestservice.enums.CreditStatus;

import java.util.List;

/**
 * Business service defining credit request lifecycle operations.
 */
public interface CreditRequestService {

    CreditRequestResponseDTO createCreditRequest(CreditRequestRequestDTO requestDTO);

    CreditRequestResponseDTO getCreditRequestById(String id);

    List<CreditRequestResponseDTO> getAllCreditRequests();

    List<CreditRequestResponseDTO> getCreditRequestsByCustomer(Long customerId);

    CreditRequestResponseDTO processCreditRequestDecision(String id, CreditStatus status, String rejectionReason);
}
