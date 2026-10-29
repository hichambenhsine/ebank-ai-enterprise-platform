package org.glsid.accountservice.web;

import org.glsid.accountservice.dto.AccountOperationDTO;
import org.glsid.accountservice.dto.BankAccountRequestDTO;
import org.glsid.accountservice.dto.BankAccountResponseDTO;
import org.glsid.accountservice.dto.CustomerDTO;
import org.glsid.accountservice.enums.AccountStatus;
import org.glsid.accountservice.enums.AccountType;
import org.glsid.accountservice.enums.OperationType;
import org.glsid.accountservice.exception.BalanceNotSufficientException;
import org.glsid.accountservice.exception.BankAccountNotFoundException;
import org.glsid.accountservice.service.BankAccountService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BankAccountRestController.class)
class BankAccountRestControllerTest {

    private static final String BASE_URL = "/accounts";
    private static final String ACCOUNT_ID = "acc-0001";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BankAccountService bankAccountService;

    @Test
    @DisplayName("POST /accounts should create an account and return the created payload")
    void createAccountShouldReturnCreatedPayload() throws Exception {
        when(bankAccountService.saveBankAccount(any(BankAccountRequestDTO.class)))
                .thenReturn(buildAccountResponse());

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "initialBalance": 9000.0,
                                  "currency": "EUR",
                                  "type": "CURRENT",
                                  "customerId": 7
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(ACCOUNT_ID))
                .andExpect(jsonPath("$.balance").value(9000.0))
                .andExpect(jsonPath("$.currency").value("EUR"))
                .andExpect(jsonPath("$.status").value("PENDING_ACTIVATION"))
                .andExpect(jsonPath("$.type").value("CURRENT"))
                .andExpect(jsonPath("$.customerId").value(7));

        ArgumentCaptor<BankAccountRequestDTO> requestCaptor = ArgumentCaptor.forClass(BankAccountRequestDTO.class);
        verify(bankAccountService).saveBankAccount(requestCaptor.capture());
        assertThat(requestCaptor.getValue().getInitialBalance()).isEqualTo(9000.0);
        assertThat(requestCaptor.getValue().getType()).isEqualTo(AccountType.CURRENT);
        assertThat(requestCaptor.getValue().getCustomerId()).isEqualTo(7L);
    }

    @Test
    @DisplayName("GET /accounts/{id} should return the account enriched with its customer")
    void getAccountShouldReturnEnrichedAccount() throws Exception {
        when(bankAccountService.getBankAccount(ACCOUNT_ID)).thenReturn(buildAccountResponse());

        mockMvc.perform(get(BASE_URL + "/{id}", ACCOUNT_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ACCOUNT_ID))
                .andExpect(jsonPath("$.balance").value(9000.0))
                .andExpect(jsonPath("$.customer.id").value(7))
                .andExpect(jsonPath("$.customer.firstName").value("Jane"))
                .andExpect(jsonPath("$.customer.lastName").value("Doe"));

        verify(bankAccountService).getBankAccount(ACCOUNT_ID);
    }

    @Test
    @DisplayName("GET /accounts/{id} should return a standardized 404 error when the account is missing")
    void getAccountShouldReturnNotFoundError() throws Exception {
        when(bankAccountService.getBankAccount("acc-missing"))
                .thenThrow(new BankAccountNotFoundException("BankAccount not found with ID: acc-missing"));

        mockMvc.perform(get(BASE_URL + "/{id}", "acc-missing"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("BankAccount not found with ID: acc-missing"))
                .andExpect(jsonPath("$.path").value("/accounts/acc-missing"))
                .andExpect(jsonPath("$.timestamp").exists());

        verify(bankAccountService).getBankAccount("acc-missing");
    }

    @Test
    @DisplayName("GET /accounts should return the list of every bank account")
    void listAccountsShouldReturnAllAccounts() throws Exception {
        when(bankAccountService.listBankAccounts()).thenReturn(List.of(buildAccountResponse()));

        mockMvc.perform(get(BASE_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(ACCOUNT_ID))
                .andExpect(jsonPath("$[0].customer.id").value(7));

        verify(bankAccountService).listBankAccounts();
    }

    @Test
    @DisplayName("POST /accounts/{accountId}/debit should return the persisted debit operation")
    void debitShouldReturnDebitOperation() throws Exception {
        when(bankAccountService.debit(ACCOUNT_ID, 250.0, "ATM withdrawal"))
                .thenReturn(buildOperationResponse(1L, 250.0, OperationType.DEBIT, "ATM withdrawal"));

        mockMvc.perform(post(BASE_URL + "/{accountId}/debit", ACCOUNT_ID)
                        .param("amount", "250")
                        .param("description", "ATM withdrawal"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.amount").value(250.0))
                .andExpect(jsonPath("$.type").value("DEBIT"))
                .andExpect(jsonPath("$.description").value("ATM withdrawal"));

        verify(bankAccountService).debit(ACCOUNT_ID, 250.0, "ATM withdrawal");
    }

    @Test
    @DisplayName("POST /accounts/{accountId}/debit should return 400 when the balance is insufficient")
    void debitShouldReturnBadRequestOnInsufficientBalance() throws Exception {
        doThrow(new BalanceNotSufficientException("Insufficient balance in account ID: " + ACCOUNT_ID))
                .when(bankAccountService).debit(ACCOUNT_ID, 250.0, "ATM withdrawal");

        mockMvc.perform(post(BASE_URL + "/{accountId}/debit", ACCOUNT_ID)
                        .param("amount", "250")
                        .param("description", "ATM withdrawal"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Insufficient balance in account ID: " + ACCOUNT_ID))
                .andExpect(jsonPath("$.path").value("/accounts/" + ACCOUNT_ID + "/debit"));
    }

    @Test
    @DisplayName("POST /accounts/{accountId}/credit should return the persisted credit operation")
    void creditShouldReturnCreditOperation() throws Exception {
        when(bankAccountService.credit(ACCOUNT_ID, 1500.0, "Salary deposit"))
                .thenReturn(buildOperationResponse(2L, 1500.0, OperationType.CREDIT, "Salary deposit"));

        mockMvc.perform(post(BASE_URL + "/{accountId}/credit", ACCOUNT_ID)
                        .param("amount", "1500")
                        .param("description", "Salary deposit"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.amount").value(1500.0))
                .andExpect(jsonPath("$.type").value("CREDIT"))
                .andExpect(jsonPath("$.description").value("Salary deposit"));

        verify(bankAccountService).credit(ACCOUNT_ID, 1500.0, "Salary deposit");
    }

    @Test
    @DisplayName("POST /accounts/transfer should return 204 when the funds are moved")
    void transferShouldReturnNoContent() throws Exception {
        mockMvc.perform(post(BASE_URL + "/transfer")
                        .param("sourceAccountId", ACCOUNT_ID)
                        .param("destinationAccountId", "acc-0002")
                        .param("amount", "300"))
                .andExpect(status().isNoContent());

        verify(bankAccountService).transfer(ACCOUNT_ID, "acc-0002", 300.0);
    }

    @Test
    @DisplayName("GET /accounts/{accountId}/operations should return the account ledger history")
    void getAccountHistoryShouldReturnOperations() throws Exception {
        when(bankAccountService.accountHistory(ACCOUNT_ID)).thenReturn(List.of(
                buildOperationResponse(1L, 250.0, OperationType.DEBIT, "ATM withdrawal"),
                buildOperationResponse(2L, 1500.0, OperationType.CREDIT, "Salary deposit")
        ));

        mockMvc.perform(get(BASE_URL + "/{accountId}/operations", ACCOUNT_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].type").value("DEBIT"))
                .andExpect(jsonPath("$[1].type").value("CREDIT"));

        verify(bankAccountService).accountHistory(ACCOUNT_ID);
    }

    private BankAccountResponseDTO buildAccountResponse() {
        return BankAccountResponseDTO.builder()
                .id(ACCOUNT_ID)
                .balance(9000.0)
                .createdAt(LocalDateTime.of(2026, 3, 14, 9, 30))
                .currency("EUR")
                .status(AccountStatus.PENDING_ACTIVATION)
                .type(AccountType.CURRENT)
                .customerId(7L)
                .customer(CustomerDTO.builder()
                        .id(7L)
                        .firstName("Jane")
                        .lastName("Doe")
                        .email("jane.doe@ebank.ai")
                        .identityNumber("CIN7")
                        .phoneNumber("+212600000000")
                        .customerType("INDIVIDUAL")
                        .status("ACTIVE")
                        .build())
                .build();
    }

    private AccountOperationDTO buildOperationResponse(Long id, double amount, OperationType type, String description) {
        return AccountOperationDTO.builder()
                .id(id)
                .amount(amount)
                .type(type)
                .description(description)
                .operationDate(LocalDateTime.of(2026, 3, 15, 10, 0))
                .build();
    }
}
