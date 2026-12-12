package org.glsid.accountservice.service;

import org.glsid.accountservice.dto.AccountOperationDTO;
import org.glsid.accountservice.dto.BankAccountRequestDTO;
import org.glsid.accountservice.dto.BankAccountResponseDTO;
import org.glsid.accountservice.exception.BalanceNotSufficientException;
import org.glsid.accountservice.exception.BankAccountNotFoundException;

import java.util.List;

/**
 * Business service interface defining core bank account contracts and ledger operations.
 */
public interface BankAccountService {

    BankAccountResponseDTO saveBankAccount(BankAccountRequestDTO bankAccountRequestDTO);

    BankAccountResponseDTO getBankAccount(String id) throws BankAccountNotFoundException;

    List<BankAccountResponseDTO> listBankAccounts();

    AccountOperationDTO debit(String accountId, double amount, String description)
            throws BankAccountNotFoundException, BalanceNotSufficientException;

    AccountOperationDTO credit(String accountId, double amount, String description)
            throws BankAccountNotFoundException;

    void transfer(String accountIdSource, String accountIdDestination, double amount)
            throws BankAccountNotFoundException, BalanceNotSufficientException;

    List<AccountOperationDTO> accountHistory(String accountId);
}
