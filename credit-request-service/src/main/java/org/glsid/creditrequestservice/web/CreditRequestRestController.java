package org.glsid.creditrequestservice.web;

import lombok.RequiredArgsConstructor;
import org.glsid.creditrequestservice.dto.CreditRequestRequestDTO;
import org.glsid.creditrequestservice.dto.CreditRequestResponseDTO;
import org.glsid.creditrequestservice.enums.CreditStatus;
import org.glsid.creditrequestservice.service.CreditRequestService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller exposing client submission and advisor review endpoints for credit requests.
 */
@RestController
@RequestMapping("/api/credit-requests")
@RequiredArgsConstructor
@CrossOrigin("*")
public class CreditRequestRestController {

    private final CreditRequestService creditRequestService;

    @PostMapping
    public ResponseEntity<CreditRequestResponseDTO> createCreditRequest(
            @RequestBody CreditRequestRequestDTO requestDTO) {
        CreditRequestResponseDTO responseDTO = creditRequestService.createCreditRequest(requestDTO);
        return new ResponseEntity<>(responseDTO, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CreditRequestResponseDTO> getCreditRequestById(@PathVariable("id") String id) {
        CreditRequestResponseDTO responseDTO = creditRequestService.getCreditRequestById(id);
        return ResponseEntity.ok(responseDTO);
    }

    @GetMapping
    public ResponseEntity<List<CreditRequestResponseDTO>> getAllCreditRequests() {
        List<CreditRequestResponseDTO> creditRequests = creditRequestService.getAllCreditRequests();
        return ResponseEntity.ok(creditRequests);
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<CreditRequestResponseDTO>> getCreditRequestsByCustomer(
            @PathVariable("customerId") Long customerId) {
        List<CreditRequestResponseDTO> creditRequests = creditRequestService.getCreditRequestsByCustomer(customerId);
        return ResponseEntity.ok(creditRequests);
    }

    @PutMapping("/{id}/process")
    public ResponseEntity<CreditRequestResponseDTO> processCreditRequestDecision(
            @PathVariable("id") String id,
            @RequestParam("status") CreditStatus status,
            @RequestParam(name = "rejectionReason", required = false) String rejectionReason) {
        CreditRequestResponseDTO responseDTO = creditRequestService
                .processCreditRequestDecision(id, status, rejectionReason);
        return ResponseEntity.ok(responseDTO);
    }
}
