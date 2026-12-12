package org.glsid.accountservice.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.glsid.accountservice.dto.AccountOperationDTO;
import org.glsid.accountservice.dto.BankAccountRequestDTO;
import org.glsid.accountservice.dto.BankAccountResponseDTO;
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
@Tag(name = "Bank Accounts", description = "Endpoints for managing customer bank accounts")
public class BankAccountRestController {

    private final BankAccountService bankAccountService;

    @PostMapping
    public ResponseEntity<BankAccountResponseDTO> createAccount(@RequestBody BankAccountRequestDTO requestDTO) {
        BankAccountResponseDTO responseDTO = bankAccountService.saveBankAccount(requestDTO);
        return new ResponseEntity<>(responseDTO, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get bank account by ID", description = "Retrieves a bank account by ID and enriches it with customer details via OpenFeign")
    @ApiResponse(responseCode = "200", description = "Account found and details retrieved successfully")
    @ApiResponse(responseCode = "404", description = "Bank account not found")
    public ResponseEntity<BankAccountResponseDTO> getAccount(@PathVariable String id)
            throws BankAccountNotFoundException {
        BankAccountResponseDTO responseDTO = bankAccountService.getBankAccount(id);
        return ResponseEntity.ok(responseDTO);
    }

    @GetMapping
    @Operation(summary = "List all bank accounts", description = "Retrieves all registered bank accounts with customer details")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved list of bank accounts")
    public ResponseEntity<List<BankAccountResponseDTO>> listAccounts() {
        List<BankAccountResponseDTO> accounts = bankAccountService.listBankAccounts();
        return ResponseEntity.ok(accounts);
    }

    @PostMapping("/{accountId}/debit")
    public ResponseEntity<AccountOperationDTO> debit(
            @PathVariable String accountId,
            @RequestParam double amount,
            @RequestParam String description)
            throws BankAccountNotFoundException, BalanceNotSufficientException {
        AccountOperationDTO operationDTO = bankAccountService.debit(accountId, amount, description);
        return ResponseEntity.ok(operationDTO);
    }

    @PostMapping("/{accountId}/credit")
    public ResponseEntity<AccountOperationDTO> credit(
            @PathVariable String accountId,
            @RequestParam double amount,
            @RequestParam String description)
            throws BankAccountNotFoundException {
        AccountOperationDTO operationDTO = bankAccountService.credit(accountId, amount, description);
        return ResponseEntity.ok(operationDTO);
    }

    @PostMapping("/transfer")
    public ResponseEntity<Void> transfer(
            @RequestParam String sourceAccountId,
            @RequestParam String destinationAccountId,
            @RequestParam double amount)
            throws BankAccountNotFoundException, BalanceNotSufficientException {
        bankAccountService.transfer(sourceAccountId, destinationAccountId, amount);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{accountId}/operations")
    public ResponseEntity<List<AccountOperationDTO>> getAccountHistory(@PathVariable String accountId) {
        List<AccountOperationDTO> history = bankAccountService.accountHistory(accountId);
        return ResponseEntity.ok(history);
    }
}