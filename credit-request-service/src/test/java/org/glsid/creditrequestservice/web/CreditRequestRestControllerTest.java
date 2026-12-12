package org.glsid.creditrequestservice.web;

import org.glsid.creditrequestservice.dto.CreditRequestRequestDTO;
import org.glsid.creditrequestservice.dto.CreditRequestResponseDTO;
import org.glsid.creditrequestservice.dto.CustomerDTO;
import org.glsid.creditrequestservice.enums.CreditStatus;
import org.glsid.creditrequestservice.service.CreditRequestService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = CreditRequestRestController.class)
class CreditRequestRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CreditRequestService creditRequestService;

    @Test
    @DisplayName("POST /api/credit-requests - Should create a credit request and return 201 CREATED")
    void createCreditRequest_ShouldReturnCreated() throws Exception {
        // Given
        CreditRequestResponseDTO responseDTO = CreditRequestResponseDTO.builder()
                .id("REQ-100")
                .customerId(1L)
                .amount(10000.0)
                .durationMonths(24)
                .status(CreditStatus.PENDING)
                .build();

        given(creditRequestService.createCreditRequest(any(CreditRequestRequestDTO.class)))
                .willReturn(responseDTO);

        String payload = """
                {
                  "amount": 10000.0,
                  "durationMonths": 24,
                  "customerId": 1
                }
                """;

        // When & Then
        mockMvc.perform(post("/api/credit-requests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("REQ-100"))
                .andExpect(jsonPath("$.amount").value(10000.0))
                .andExpect(jsonPath("$.durationMonths").value(24))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.customerId").value(1));
    }

    @Test
    @DisplayName("GET /api/credit-requests/REQ-100 - Should return 200 OK with enriched account details")
    void getCreditRequestById_ShouldReturnEnrichedRequest() throws Exception {
        // Given
        CustomerDTO customer = CustomerDTO.builder()
                .id(1L)
                .firstName("Mohamed")
                .lastName("Youssfi")
                .email("med@gmail.com")
                .build();

        CreditRequestResponseDTO responseDTO = CreditRequestResponseDTO.builder()
                .id("REQ-100")
                .customerId(1L)
                .amount(10000.0)
                .durationMonths(24)
                .status(CreditStatus.PENDING)
                .customer(customer)
                .build();

        given(creditRequestService.getCreditRequestById("REQ-100")).willReturn(responseDTO);

        // When & Then
        mockMvc.perform(get("/api/credit-requests/REQ-100")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("REQ-100"))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.customer.firstName").value("Mohamed"))
                .andExpect(jsonPath("$.customer.lastName").value("Youssfi"));
    }

    @Test
    @DisplayName("PUT /api/credit-requests/REQ-100/process - Should approve the request and return 200 OK")
    void processCreditRequestDecision_ShouldReturnApprovedRequest() throws Exception {
        // Given
        CreditRequestResponseDTO responseDTO = CreditRequestResponseDTO.builder()
                .id("REQ-100")
                .customerId(1L)
                .amount(10000.0)
                .durationMonths(24)
                .status(CreditStatus.APPROVED)
                .build();

        given(creditRequestService.processCreditRequestDecision("REQ-100", CreditStatus.APPROVED, null))
                .willReturn(responseDTO);

        // When & Then
        mockMvc.perform(put("/api/credit-requests/REQ-100/process")
                        .param("status", "APPROVED")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("REQ-100"))
                .andExpect(jsonPath("$.status").value("APPROVED"));
    }
}
