package org.glsid.accountservice.service;

import org.glsid.accountservice.client.CustomerRestClient;
import org.glsid.accountservice.dto.BankAccountResponseDTO;
import org.glsid.accountservice.dto.CustomerDTO;
import org.glsid.accountservice.entities.BankAccount;
import org.glsid.accountservice.enums.AccountType;
import org.glsid.accountservice.exception.BankAccountNotFoundException;
import org.glsid.accountservice.mapper.AccountMapper;
import org.glsid.accountservice.repository.AccountOperationRepository;
import org.glsid.accountservice.repository.BankAccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class BankAccountServiceImplTest {

    @Mock
    private BankAccountRepository bankAccountRepository;

    @Mock
    private AccountOperationRepository accountOperationRepository;

    @Mock
    private AccountMapper accountMapper;

    @Mock
    private CustomerRestClient customerRestClient;

    @InjectMocks
    private BankAccountServiceImpl bankAccountService;

    private BankAccount account;
    private CustomerDTO customer;
    private BankAccountResponseDTO responseDTO;

    @BeforeEach
    void setUp() {
        account = BankAccount.builder()
                .id("ACC-100")
                .balance(5000.0)
                .type(AccountType.CURRENT)
                .customerId(1L)
                .build();

        customer = CustomerDTO.builder()
                .id(1L)
                .firstName("Mohamed")
                .lastName("Youssfi")
                .email("med@gmail.com")
                .build();

        responseDTO = BankAccountResponseDTO.builder()
                .id("ACC-100")
                .balance(5000.0)
                .type(AccountType.CURRENT)
                .customer(customer)
                .build();
    }

    @Test
    @DisplayName("Should return bank account enriched with customer details when account exists")
    void getBankAccount_WhenAccountExists_ShouldReturnAccountWithCustomer() {
        // Given
        given(bankAccountRepository.findById("ACC-100")).willReturn(Optional.of(account));
        given(accountMapper.fromBankAccount(account)).willReturn(responseDTO);
        given(customerRestClient.findCustomerById(1L)).willReturn(customer);

        // When
        BankAccountResponseDTO result = bankAccountService.getBankAccount("ACC-100");

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo("ACC-100");
        assertThat(result.getCustomer()).isNotNull();
        assertThat(result.getCustomer().getId()).isEqualTo(1L);
        assertThat(result.getCustomer().getFirstName()).isEqualTo("Mohamed");
        assertThat(result.getCustomer().getLastName()).isEqualTo("Youssfi");

        verify(bankAccountRepository).findById("ACC-100");
        verify(accountMapper).fromBankAccount(account);
        verify(customerRestClient).findCustomerById(1L);
    }

    @Test
    @DisplayName("Should throw BankAccountNotFoundException when bank account is not found")
    void getBankAccount_WhenAccountNotFound_ShouldThrowException() {
        // Given
        given(bankAccountRepository.findById("ACC-UNKNOWN")).willReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> bankAccountService.getBankAccount("ACC-UNKNOWN"))
                .isInstanceOf(BankAccountNotFoundException.class)
                .hasMessageContaining("ACC-UNKNOWN");

        verify(bankAccountRepository).findById("ACC-UNKNOWN");
        verifyNoInteractions(accountMapper, customerRestClient);
    }

    @Test
    @DisplayName("Should return list of all bank accounts enriched with customer details")
    void listBankAccounts_ShouldReturnAllAccountsWithCustomers() {
        // Given
        given(bankAccountRepository.findAll()).willReturn(List.of(account));
        given(accountMapper.fromBankAccount(any(BankAccount.class))).willReturn(responseDTO);
        given(customerRestClient.findCustomerById(1L)).willReturn(customer);

        // When
        List<BankAccountResponseDTO> results = bankAccountService.listBankAccounts();

        // Then
        assertThat(results).hasSize(1);
        assertThat(results.get(0).getId()).isEqualTo("ACC-100");
        assertThat(results.get(0).getCustomer()).isNotNull();
        assertThat(results.get(0).getCustomer().getFirstName()).isEqualTo("Mohamed");

        verify(bankAccountRepository).findAll();
        verify(accountMapper).fromBankAccount(account);
        verify(customerRestClient).findCustomerById(1L);
    }
}
