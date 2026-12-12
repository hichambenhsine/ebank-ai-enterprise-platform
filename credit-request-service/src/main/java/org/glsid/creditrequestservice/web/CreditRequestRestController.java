package org.glsid.creditrequestservice.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Credit Requests", description = "Endpoints for client credit submissions and advisor management")
public class CreditRequestRestController {

    private final CreditRequestService creditRequestService;

    @PostMapping
    @Operation(summary = "Submit a credit request", description = "Client pathway: Creates a new credit application in PENDING status and emits a Kafka event")
    @ApiResponse(responseCode = "201", description = "Credit request created successfully")
    public ResponseEntity<CreditRequestResponseDTO> createCreditRequest(
            @RequestBody CreditRequestRequestDTO requestDTO) {
        CreditRequestResponseDTO responseDTO = creditRequestService.createCreditRequest(requestDTO);
        return new ResponseEntity<>(responseDTO, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get credit request by ID", description = "Retrieves loan details enriched with customer information")
    @ApiResponse(responseCode = "200", description = "Credit request found")
    @ApiResponse(responseCode = "404", description = "Credit request not found")
    public ResponseEntity<CreditRequestResponseDTO> getCreditRequestById(@PathVariable("id") String id) {
        CreditRequestResponseDTO responseDTO = creditRequestService.getCreditRequestById(id);
        return ResponseEntity.ok(responseDTO);
    }

    @GetMapping
    @Operation(summary = "List all credit requests", description = "Advisor pathway: Retrieves all pending, approved, and rejected loan applications")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved list")
    public ResponseEntity<List<CreditRequestResponseDTO>> getAllCreditRequests() {
        List<CreditRequestResponseDTO> creditRequests = creditRequestService.getAllCreditRequests();
        return ResponseEntity.ok(creditRequests);
    }

    @GetMapping("/customer/{customerId}")
    @Operation(summary = "List credit requests by customer", description = "Retrieves all credit applications for a specific customer ID")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved customer credit applications")
    public ResponseEntity<List<CreditRequestResponseDTO>> getCreditRequestsByCustomer(
            @PathVariable("customerId") Long customerId) {
        List<CreditRequestResponseDTO> creditRequests = creditRequestService.getCreditRequestsByCustomer(customerId);
        return ResponseEntity.ok(creditRequests);
    }

    @PutMapping("/{id}/process")
    @Operation(summary = "Process advisor decision", description = "Advisor pathway: Approves or rejects a loan request and emits a decision event to Kafka")
    @ApiResponse(responseCode = "200", description = "Decision processed successfully")
    public ResponseEntity<CreditRequestResponseDTO> processCreditRequestDecision(
            @PathVariable("id") String id,
            @RequestParam("status") CreditStatus status,
            @RequestParam(name = "rejectionReason", required = false) String rejectionReason) {
        CreditRequestResponseDTO responseDTO = creditRequestService
                .processCreditRequestDecision(id, status, rejectionReason);
        return ResponseEntity.ok(responseDTO);
    }
}
