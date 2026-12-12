package org.glsid.accountservice.config;

import lombok.RequiredArgsConstructor;
import org.glsid.accountservice.dto.BankAccountRequestDTO;
import org.glsid.accountservice.dto.BankAccountResponseDTO;
import org.glsid.accountservice.enums.AccountType;
import org.glsid.accountservice.service.BankAccountService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Development data initialization component.
 * Active strictly under the 'dev' profile to avoid contaminating test or production databases.
 */
@Configuration
@Profile("dev")
@RequiredArgsConstructor
public class AccountDataInitializer {

    private final BankAccountService bankAccountService;

    @Bean
    CommandLineRunner commandLineRunner() {
        return args -> {
            BankAccountRequestDTO currentAccountRequest = BankAccountRequestDTO.builder()
                    .initialBalance(9000.0)
                    .type(AccountType.CURRENT)
                    .currency("EUR")
                    .customerId(1L)
                    .build();

            BankAccountRequestDTO savingAccountRequest = BankAccountRequestDTO.builder()
                    .initialBalance(25000.0)
                    .type(AccountType.SAVINGS)
                    .currency("EUR")
                    .customerId(1L)
                    .build();

            BankAccountResponseDTO currentAccount = bankAccountService.saveBankAccount(currentAccountRequest);
            BankAccountResponseDTO savingAccount = bankAccountService.saveBankAccount(savingAccountRequest);

            bankAccountService.credit(currentAccount.getId(), 1500.0, "Initial salary deposit");
            bankAccountService.debit(currentAccount.getId(), 450.0, "Office equipment purchase");

            bankAccountService.credit(savingAccount.getId(), 2000.0, "Monthly savings deposit");
            bankAccountService.transfer(currentAccount.getId(), savingAccount.getId(), 1000.0);
        };
    }
}
