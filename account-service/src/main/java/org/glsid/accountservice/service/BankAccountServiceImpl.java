package org.glsid.accountservice.service;

import lombok.RequiredArgsConstructor;
import org.glsid.accountservice.dto.AccountOperationDTO;
import org.glsid.accountservice.dto.BankAccountRequestDTO;
import org.glsid.accountservice.dto.BankAccountResponseDTO;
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
@RequiredArgsConstructor
public class BankAccountServiceImpl implements BankAccountService {

    private final BankAccountRepository bankAccountRepository;
    private final AccountOperationRepository accountOperationRepository;
    private final AccountMapper accountMapper;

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
        return accountMapper.fromBankAccount(bankAccount);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BankAccountResponseDTO> listBankAccounts() {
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
