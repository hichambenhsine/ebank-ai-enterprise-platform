package org.glsid.accountservice.service;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.glsid.accountservice.client.CustomerRestClient;
import org.glsid.accountservice.dto.AccountOperationDTO;
import org.glsid.accountservice.dto.BankAccountRequestDTO;
import org.glsid.accountservice.dto.BankAccountResponseDTO;
import org.glsid.accountservice.dto.CustomerDTO;
import org.glsid.accountservice.entities.AccountOperation;
import org.glsid.accountservice.entities.BankAccount;
import org.glsid.accountservice.enums.AccountStatus;
import org.glsid.accountservice.enums.OperationType;
import org.glsid.accountservice.exception.BalanceNotSufficientException;
import org.glsid.accountservice.exception.BankAccountNotFoundException;
import org.glsid.accountservice.mapper.AccountMapper;
import org.glsid.accountservice.repository.AccountOperationRepository;
import org.glsid.accountservice.repository.BankAccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;


/**
 * Service implementation containing core domain rules and transaction management for bank accounts.
 */
@Service
@Transactional
@Slf4j
@RequiredArgsConstructor
public class BankAccountServiceImpl implements BankAccountService {

    private final BankAccountRepository bankAccountRepository;
    private final AccountOperationRepository accountOperationRepository;
    private final AccountMapper accountMapper;
    private final CustomerRestClient customerRestClient;

    @Override
    public BankAccountResponseDTO saveBankAccount(BankAccountRequestDTO requestDTO) {
        BankAccount bankAccount = accountMapper.toBankAccount(requestDTO);
        bankAccount.setId(UUID.randomUUID().toString());
        bankAccount.setCreatedAt(LocalDateTime.now());
        bankAccount.setStatus(AccountStatus.PENDING_ACTIVATION);

        BankAccount savedAccount = bankAccountRepository.save(bankAccount);
        return accountMapper.fromBankAccount(savedAccount);
    }

    @Override
    @Transactional(readOnly = true)
    public BankAccountResponseDTO getBankAccount(String id) throws BankAccountNotFoundException {
        BankAccount bankAccount = bankAccountRepository.findById(id)
                .orElseThrow(() -> new BankAccountNotFoundException("BankAccount not found with ID: " + id));

        BankAccountResponseDTO responseDTO = accountMapper.fromBankAccount(bankAccount);

        CustomerDTO customer = customerRestClient.findCustomerById(bankAccount.getCustomerId());
        responseDTO.setCustomer(customer);

        return responseDTO;
    }

    @Override
    @Transactional(readOnly = true)
    @CircuitBreaker(name = "customerService", fallbackMethod = "getDefaultCustomerAccount")
    public List<BankAccountResponseDTO> listBankAccounts() {
        List<BankAccount> bankAccounts = bankAccountRepository.findAll();

        return bankAccounts.stream().map(bankAccount -> {
            BankAccountResponseDTO responseDTO = accountMapper.fromBankAccount(bankAccount);

            CustomerDTO customer = customerRestClient.findCustomerById(bankAccount.getCustomerId());
            responseDTO.setCustomer(customer);

            return responseDTO;
        }).collect(Collectors.toList());
    }

    /**
     * Degraded fallback for {@link #listBankAccounts()} when customer-service is unavailable.
     * Returns persisted accounts without remote customer enrichment.
     *
     * @param throwable the failure that triggered the circuit breaker
     * @return bank accounts without customer details
     */
    private List<BankAccountResponseDTO> getDefaultCustomerAccount(Throwable throwable) {
        log.warn("Customer service unavailable, returning bank accounts without customer details: {}",
                throwable.getMessage());

        return bankAccountRepository.findAll().stream()
                .map(accountMapper::fromBankAccount)
                .collect(Collectors.toList());
    }

    @Override
    public AccountOperationDTO debit(String accountId, double amount, String description)
            throws BankAccountNotFoundException, BalanceNotSufficientException {
        BankAccount bankAccount = bankAccountRepository.findById(accountId)
                .orElseThrow(() -> new BankAccountNotFoundException("BankAccount not found with ID: " + accountId));

        if (bankAccount.getBalance() < amount) {
            throw new BalanceNotSufficientException("Insufficient balance in account ID: " + accountId);
        }

        bankAccount.setBalance(bankAccount.getBalance() - amount);
        bankAccountRepository.save(bankAccount);

        AccountOperation operation = AccountOperation.builder()
                .operationDate(LocalDateTime.now())
                .amount(amount)
                .type(OperationType.DEBIT)
                .description(description)
                .bankAccount(bankAccount)
                .build();

        AccountOperation savedOperation = accountOperationRepository.save(operation);
        return accountMapper.fromAccountOperation(savedOperation);
    }

    @Override
    public AccountOperationDTO credit(String accountId, double amount, String description)
            throws BankAccountNotFoundException {
        BankAccount bankAccount = bankAccountRepository.findById(accountId)
                .orElseThrow(() -> new BankAccountNotFoundException("BankAccount not found with ID: " + accountId));

        bankAccount.setBalance(bankAccount.getBalance() + amount);
        bankAccountRepository.save(bankAccount);

        AccountOperation operation = AccountOperation.builder()
                .operationDate(LocalDateTime.now())
                .amount(amount)
                .type(OperationType.CREDIT)
                .description(description)
                .bankAccount(bankAccount)
                .build();

        AccountOperation savedOperation = accountOperationRepository.save(operation);
        return accountMapper.fromAccountOperation(savedOperation);
    }

    @Override
    public void transfer(String accountIdSource, String accountIdDestination, double amount)
            throws BankAccountNotFoundException, BalanceNotSufficientException {
        debit(accountIdSource, amount, "Transfer to " + accountIdDestination);
        credit(accountIdDestination, amount, "Transfer from " + accountIdSource);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AccountOperationDTO> accountHistory(String accountId) {
        return accountOperationRepository.findByBankAccountId(accountId).stream()
                .map(accountMapper::fromAccountOperation)
                .collect(Collectors.toList());
    }
}
