package org.glsid.accountservice.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.glsid.accountservice.dto.AccountOperationDTO;
import org.glsid.accountservice.dto.BankAccountRequestDTO;
import org.glsid.accountservice.dto.BankAccountResponseDTO;
import org.glsid.accountservice.dto.ErrorResponseDTO;
import org.glsid.accountservice.exception.BalanceNotSufficientException;
import org.glsid.accountservice.exception.BankAccountNotFoundException;
import org.glsid.accountservice.service.BankAccountService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller exposing HTTP endpoints for bank account management and transaction ledgers.
 */
@RestController
@RequestMapping("/accounts")
@RequiredArgsConstructor
@Tag(name = "Bank Accounts", description = "Bank account management, balance consultation and ledger operations")
public class BankAccountRestController {

    private final BankAccountService bankAccountService;

    @Operation(
            summary = "Create a new bank account",
            description = "Persists a new bank account with a generated identifier and the PENDING_ACTIVATION status."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Bank account successfully created")
    })
    @PostMapping
    public ResponseEntity<BankAccountResponseDTO> createAccount(@RequestBody BankAccountRequestDTO requestDTO) {
        BankAccountResponseDTO responseDTO = bankAccountService.saveBankAccount(requestDTO);
        return new ResponseEntity<>(responseDTO, HttpStatus.CREATED);
    }

    @Operation(
            summary = "Retrieve a bank account by identifier",
            description = "Returns the account along with its customer profile. When customer-service is "
                    + "unavailable, the OpenFeign fallback factory returns a degraded customer payload."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Bank account found"),
            @ApiResponse(responseCode = "404", description = "No bank account matches the given identifier",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<BankAccountResponseDTO> getAccount(
            @Parameter(description = "Unique identifier of the bank account", example = "6f1c2d3e-4b5a-4c6d-8e9f-0a1b2c3d4e5f")
            @PathVariable String id)
            throws BankAccountNotFoundException {
        BankAccountResponseDTO responseDTO = bankAccountService.getBankAccount(id);
        return ResponseEntity.ok(responseDTO);
    }

    @Operation(
            summary = "List all bank accounts",
            description = "Returns every bank account enriched with its customer profile."
    )
    @ApiResponse(responseCode = "200", description = "Bank accounts successfully retrieved")
    @GetMapping
    public ResponseEntity<List<BankAccountResponseDTO>> listAccounts() {
        List<BankAccountResponseDTO> accounts = bankAccountService.listBankAccounts();
        return ResponseEntity.ok(accounts);
    }

    @Operation(
            summary = "Debit a bank account",
            description = "Withdraws the requested amount from the account balance and records a DEBIT ledger operation."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Debit operation successfully recorded"),
            @ApiResponse(responseCode = "400", description = "Insufficient balance for the requested amount",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "No bank account matches the given identifier",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @PostMapping("/{accountId}/debit")
    public ResponseEntity<AccountOperationDTO> debit(
            @Parameter(description = "Unique identifier of the bank account", example = "6f1c2d3e-4b5a-4c6d-8e9f-0a1b2c3d4e5f")
            @PathVariable String accountId,
            @Parameter(description = "Amount to withdraw", example = "250.0")
            @RequestParam double amount,
            @Parameter(description = "Business description of the debit operation", example = "ATM withdrawal")
            @RequestParam String description)
            throws BankAccountNotFoundException, BalanceNotSufficientException {
        AccountOperationDTO operationDTO = bankAccountService.debit(accountId, amount, description);
        return ResponseEntity.ok(operationDTO);
    }

    @Operation(
            summary = "Credit a bank account",
            description = "Deposits the requested amount into the account balance and records a CREDIT ledger operation."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Credit operation successfully recorded"),
            @ApiResponse(responseCode = "404", description = "No bank account matches the given identifier",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @PostMapping("/{accountId}/credit")
    public ResponseEntity<AccountOperationDTO> credit(
            @Parameter(description = "Unique identifier of the bank account", example = "6f1c2d3e-4b5a-4c6d-8e9f-0a1b2c3d4e5f")
            @PathVariable String accountId,
            @Parameter(description = "Amount to deposit", example = "1500.0")
            @RequestParam double amount,
            @Parameter(description = "Business description of the credit operation", example = "Salary deposit")
            @RequestParam String description)
            throws BankAccountNotFoundException {
        AccountOperationDTO operationDTO = bankAccountService.credit(accountId, amount, description);
        return ResponseEntity.ok(operationDTO);
    }

    @Operation(
            summary = "Transfer funds between two bank accounts",
            description = "Debits the source account and credits the destination account with the same amount."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Transfer successfully completed"),
            @ApiResponse(responseCode = "400", description = "Insufficient balance on the source account",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "One of the bank accounts does not exist",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @PostMapping("/transfer")
    public ResponseEntity<Void> transfer(
            @Parameter(description = "Identifier of the account to debit", example = "6f1c2d3e-4b5a-4c6d-8e9f-0a1b2c3d4e5f")
            @RequestParam String sourceAccountId,
            @Parameter(description = "Identifier of the account to credit", example = "7a2d3e4f-5c6b-4d7e-9f0a-1b2c3d4e5f6a")
            @RequestParam String destinationAccountId,
            @Parameter(description = "Amount to transfer", example = "300.0")
            @RequestParam double amount)
            throws BankAccountNotFoundException, BalanceNotSufficientException {
        bankAccountService.transfer(sourceAccountId, destinationAccountId, amount);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Retrieve the ledger history of a bank account",
            description = "Returns every debit and credit operation recorded for the given bank account."
    )
    @ApiResponse(responseCode = "200", description = "Account history successfully retrieved")
    @GetMapping("/{accountId}/operations")
    public ResponseEntity<List<AccountOperationDTO>> getAccountHistory(
            @Parameter(description = "Unique identifier of the bank account", example = "6f1c2d3e-4b5a-4c6d-8e9f-0a1b2c3d4e5f")
            @PathVariable String accountId) {
        List<AccountOperationDTO> history = bankAccountService.accountHistory(accountId);
        return ResponseEntity.ok(history);
    }
}
