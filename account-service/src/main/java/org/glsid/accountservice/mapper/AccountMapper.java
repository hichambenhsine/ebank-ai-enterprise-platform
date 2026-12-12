package org.glsid.accountservice.mapper;


import org.glsid.accountservice.dto.AccountOperationDTO;
import org.glsid.accountservice.dto.BankAccountRequestDTO;
import org.glsid.accountservice.dto.BankAccountResponseDTO;
import org.glsid.accountservice.entities.AccountOperation;
import org.glsid.accountservice.entities.BankAccount;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

/**
 * Spring component responsible for mapping operations between domain entities and API DTOs.
 */
@Component
public class AccountMapper {

    /**
     * Maps a {@link BankAccount} domain entity to a {@link BankAccountResponseDTO}.
     *
     * @param bankAccount The entity instance to convert.
     * @return Corresponding response DTO instance.
     */
    public BankAccountResponseDTO fromBankAccount(BankAccount bankAccount) {
        if (bankAccount == null) return null;
        BankAccountResponseDTO responseDTO = new BankAccountResponseDTO();
        BeanUtils.copyProperties(bankAccount, responseDTO);
        return responseDTO;
    }

    /**
     * Maps a {@link BankAccountRequestDTO} payload to a new {@link BankAccount} domain entity.
     *
     * @param requestDTO The incoming request DTO.
     * @return Corresponding domain entity instance.
     */
    public BankAccount toBankAccount(BankAccountRequestDTO requestDTO) {
        if (requestDTO == null) return null;
        BankAccount bankAccount = new BankAccount();
        BeanUtils.copyProperties(requestDTO, bankAccount);
        bankAccount.setBalance(requestDTO.getInitialBalance());
        return bankAccount;
    }

    /**
     * Maps an {@link AccountOperation} domain entity to an {@link AccountOperationDTO}.
     *
     * @param operation The operation ledger entity.
     * @return Corresponding operation DTO instance.
     */
    public AccountOperationDTO fromAccountOperation(AccountOperation operation) {
        if (operation == null) return null;
        AccountOperationDTO operationDTO = new AccountOperationDTO();
        BeanUtils.copyProperties(operation, operationDTO);
        return operationDTO;
    }
}