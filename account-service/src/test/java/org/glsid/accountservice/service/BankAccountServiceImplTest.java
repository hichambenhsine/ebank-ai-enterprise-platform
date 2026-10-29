package org.glsid.accountservice.service;

import org.glsid.accountservice.client.CustomerRestClient;
import org.glsid.accountservice.dto.AccountOperationDTO;
import org.glsid.accountservice.dto.BankAccountRequestDTO;
import org.glsid.accountservice.dto.BankAccountResponseDTO;
import org.glsid.accountservice.dto.CustomerDTO;
import org.glsid.accountservice.entities.AccountOperation;
import org.glsid.accountservice.entities.BankAccount;
import org.glsid.accountservice.enums.AccountStatus;
import org.glsid.accountservice.enums.AccountType;
import org.glsid.accountservice.enums.OperationType;
import org.glsid.accountservice.exception.BalanceNotSufficientException;
import org.glsid.accountservice.exception.BankAccountNotFoundException;
import org.glsid.accountservice.mapper.AccountMapper;
import org.glsid.accountservice.repository.AccountOperationRepository;
import org.glsid.accountservice.repository.BankAccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BankAccountServiceImplTest {

    private static final String ACCOUNT_ID = "acc-0001";
    private static final Long CUSTOMER_ID = 7L;

    @Mock
    private BankAccountRepository bankAccountRepository;

    @Mock
    private AccountOperationRepository accountOperationRepository;

    @Mock
    private CustomerRestClient customerRestClient;

    private BankAccountServiceImpl bankAccountService;

    @BeforeEach
    void setUp() {
        bankAccountService = new BankAccountServiceImpl(
                bankAccountRepository,
                accountOperationRepository,
                new AccountMapper(),
                customerRestClient
        );
    }

    @Test
    @DisplayName("saveBankAccount should persist the account with a generated identifier and pending status")
    void saveBankAccountShouldPersistAccountWithGeneratedIdentity() {
        BankAccountRequestDTO request = BankAccountRequestDTO.builder()
                .initialBalance(9000.0)
                .currency("EUR")
                .type(AccountType.CURRENT)
                .customerId(CUSTOMER_ID)
                .build();
        when(bankAccountRepository.save(any(BankAccount.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        BankAccountResponseDTO response = bankAccountService.saveBankAccount(request);

        ArgumentCaptor<BankAccount> accountCaptor = ArgumentCaptor.forClass(BankAccount.class);
        verify(bankAccountRepository).save(accountCaptor.capture());
        BankAccount persistedAccount = accountCaptor.getValue();

        assertThat(persistedAccount.getId()).isNotBlank();
        assertThat(UUID.fromString(persistedAccount.getId())).isNotNull();
        assertThat(persistedAccount.getCreatedAt()).isNotNull();
        assertThat(persistedAccount.getStatus()).isEqualTo(AccountStatus.PENDING_ACTIVATION);
        assertThat(persistedAccount.getBalance()).isEqualTo(9000.0);
        assertThat(persistedAccount.getCurrency()).isEqualTo("EUR");
        assertThat(persistedAccount.getType()).isEqualTo(AccountType.CURRENT);
        assertThat(persistedAccount.getCustomerId()).isEqualTo(CUSTOMER_ID);

        assertThat(response.getId()).isEqualTo(persistedAccount.getId());
        assertThat(response.getBalance()).isEqualTo(9000.0);
        assertThat(response.getStatus()).isEqualTo(AccountStatus.PENDING_ACTIVATION);
        assertThat(response.getCustomerId()).isEqualTo(CUSTOMER_ID);
        verifyNoInteractions(customerRestClient, accountOperationRepository);
    }

    @Test
    @DisplayName("getBankAccount should return the account enriched with remote customer details")
    void getBankAccountShouldReturnAccountEnrichedWithCustomerDetails() {
        BankAccount account = buildBankAccount(ACCOUNT_ID, 1250.75, CUSTOMER_ID);
        CustomerDTO customer = buildCustomer(CUSTOMER_ID);
        when(bankAccountRepository.findById(ACCOUNT_ID)).thenReturn(Optional.of(account));
        when(customerRestClient.findCustomerById(CUSTOMER_ID)).thenReturn(customer);

        BankAccountResponseDTO response = bankAccountService.getBankAccount(ACCOUNT_ID);

        assertThat(response.getId()).isEqualTo(ACCOUNT_ID);
        assertThat(response.getBalance()).isEqualTo(1250.75);
        assertThat(response.getCurrency()).isEqualTo("EUR");
        assertThat(response.getType()).isEqualTo(AccountType.CURRENT);
        assertThat(response.getCustomer()).isEqualTo(customer);
        verify(bankAccountRepository).findById(ACCOUNT_ID);
        verify(customerRestClient).findCustomerById(CUSTOMER_ID);
    }

    @Test
    @DisplayName("getBankAccount should throw when the account does not exist and never call customer-service")
    void getBankAccountShouldThrowWhenAccountDoesNotExist() {
        when(bankAccountRepository.findById("acc-missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bankAccountService.getBankAccount("acc-missing"))
                .isInstanceOf(BankAccountNotFoundException.class)
                .hasMessageContaining("acc-missing");

        verifyNoInteractions(customerRestClient, accountOperationRepository);
        verify(bankAccountRepository, never()).save(any(BankAccount.class));
    }

    @Test
    @DisplayName("listBankAccounts should return every account enriched with its remote customer")
    void listBankAccountsShouldReturnAllAccountsEnrichedWithCustomers() {
        BankAccount firstAccount = buildBankAccount("acc-0001", 100.0, 1L);
        BankAccount secondAccount = buildBankAccount("acc-0002", 200.0, 2L);
        when(bankAccountRepository.findAll()).thenReturn(List.of(firstAccount, secondAccount));
        when(customerRestClient.findCustomerById(1L)).thenReturn(buildCustomer(1L));
        when(customerRestClient.findCustomerById(2L)).thenReturn(buildCustomer(2L));

        List<BankAccountResponseDTO> responses = bankAccountService.listBankAccounts();

        assertThat(responses).hasSize(2);
        assertThat(responses).extracting(BankAccountResponseDTO::getId)
                .containsExactly("acc-0001", "acc-0002");
        assertThat(responses).extracting(response -> response.getCustomer().getId())
                .containsExactly(1L, 2L);
        verify(customerRestClient).findCustomerById(1L);
        verify(customerRestClient).findCustomerById(2L);
    }

    @Test
    @DisplayName("debit should decrease the balance and persist a debit operation")
    void debitShouldDecreaseBalanceAndPersistOperation() {
        BankAccount account = buildBankAccount(ACCOUNT_ID, 1000.0, CUSTOMER_ID);
        when(bankAccountRepository.findById(ACCOUNT_ID)).thenReturn(Optional.of(account));
        when(bankAccountRepository.save(any(BankAccount.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(accountOperationRepository.save(any(AccountOperation.class))).thenAnswer(invocation -> {
            AccountOperation operation = invocation.getArgument(0);
            operation.setId(42L);
            return operation;
        });

        AccountOperationDTO operation = bankAccountService.debit(ACCOUNT_ID, 250.0, "ATM withdrawal");

        assertThat(operation.getId()).isEqualTo(42L);
        assertThat(operation.getAmount()).isEqualTo(250.0);
        assertThat(operation.getType()).isEqualTo(OperationType.DEBIT);
        assertThat(operation.getDescription()).isEqualTo("ATM withdrawal");
        assertThat(operation.getOperationDate()).isNotNull();
        assertThat(account.getBalance()).isEqualTo(750.0);
        verify(bankAccountRepository).save(account);

        ArgumentCaptor<AccountOperation> operationCaptor = ArgumentCaptor.forClass(AccountOperation.class);
        verify(accountOperationRepository).save(operationCaptor.capture());
        assertThat(operationCaptor.getValue().getBankAccount()).isSameAs(account);
    }

    @Test
    @DisplayName("debit should reject an amount exceeding the available balance")
    void debitShouldRejectInsufficientBalance() {
        BankAccount account = buildBankAccount(ACCOUNT_ID, 100.0, CUSTOMER_ID);
        when(bankAccountRepository.findById(ACCOUNT_ID)).thenReturn(Optional.of(account));

        assertThatThrownBy(() -> bankAccountService.debit(ACCOUNT_ID, 150.0, "Overdraft attempt"))
                .isInstanceOf(BalanceNotSufficientException.class)
                .hasMessageContaining(ACCOUNT_ID);

        verify(bankAccountRepository, never()).save(any(BankAccount.class));
        verifyNoInteractions(accountOperationRepository);
        assertThat(account.getBalance()).isEqualTo(100.0);
    }

    @Test
    @DisplayName("debit should throw when the account does not exist")
    void debitShouldThrowWhenAccountDoesNotExist() {
        when(bankAccountRepository.findById("acc-missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bankAccountService.debit("acc-missing", 10.0, "Cash withdrawal"))
                .isInstanceOf(BankAccountNotFoundException.class)
                .hasMessageContaining("acc-missing");

        verifyNoInteractions(accountOperationRepository);
        verify(bankAccountRepository, never()).save(any(BankAccount.class));
    }

    @Test
    @DisplayName("credit should increase the balance and persist a credit operation")
    void creditShouldIncreaseBalanceAndPersistOperation() {
        BankAccount account = buildBankAccount(ACCOUNT_ID, 500.0, CUSTOMER_ID);
        when(bankAccountRepository.findById(ACCOUNT_ID)).thenReturn(Optional.of(account));
        when(bankAccountRepository.save(any(BankAccount.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(accountOperationRepository.save(any(AccountOperation.class))).thenAnswer(invocation -> {
            AccountOperation operation = invocation.getArgument(0);
            operation.setId(43L);
            return operation;
        });

        AccountOperationDTO operation = bankAccountService.credit(ACCOUNT_ID, 250.0, "Salary deposit");

        assertThat(operation.getId()).isEqualTo(43L);
        assertThat(operation.getAmount()).isEqualTo(250.0);
        assertThat(operation.getType()).isEqualTo(OperationType.CREDIT);
        assertThat(operation.getDescription()).isEqualTo("Salary deposit");
        assertThat(operation.getOperationDate()).isNotNull();
        assertThat(account.getBalance()).isEqualTo(750.0);
        verify(bankAccountRepository).save(account);
    }

    @Test
    @DisplayName("credit should throw when the account does not exist")
    void creditShouldThrowWhenAccountDoesNotExist() {
        when(bankAccountRepository.findById("acc-missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bankAccountService.credit("acc-missing", 10.0, "Cash deposit"))
                .isInstanceOf(BankAccountNotFoundException.class)
                .hasMessageContaining("acc-missing");

        verifyNoInteractions(accountOperationRepository);
        verify(bankAccountRepository, never()).save(any(BankAccount.class));
    }

    @Test
    @DisplayName("transfer should debit the source account and credit the destination account")
    void transferShouldMoveFundsBetweenAccounts() {
        BankAccount sourceAccount = buildBankAccount("acc-src", 1000.0, 1L);
        BankAccount destinationAccount = buildBankAccount("acc-dst", 500.0, 2L);
        when(bankAccountRepository.findById("acc-src")).thenReturn(Optional.of(sourceAccount));
        when(bankAccountRepository.findById("acc-dst")).thenReturn(Optional.of(destinationAccount));
        when(bankAccountRepository.save(any(BankAccount.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(accountOperationRepository.save(any(AccountOperation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        bankAccountService.transfer("acc-src", "acc-dst", 300.0);

        assertThat(sourceAccount.getBalance()).isEqualTo(700.0);
        assertThat(destinationAccount.getBalance()).isEqualTo(800.0);
        verify(bankAccountRepository, times(2)).save(any(BankAccount.class));

        ArgumentCaptor<AccountOperation> operationCaptor = ArgumentCaptor.forClass(AccountOperation.class);
        verify(accountOperationRepository, times(2)).save(operationCaptor.capture());
        assertThat(operationCaptor.getAllValues())
                .extracting(AccountOperation::getType)
                .containsExactly(OperationType.DEBIT, OperationType.CREDIT);
        assertThat(operationCaptor.getAllValues())
                .extracting(AccountOperation::getDescription)
                .containsExactly("Transfer to acc-dst", "Transfer from acc-src");
    }

    @Test
    @DisplayName("transfer should propagate a not found exception without altering any balance")
    void transferShouldPropagateMissingAccountException() {
        when(bankAccountRepository.findById("acc-src")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bankAccountService.transfer("acc-src", "acc-dst", 300.0))
                .isInstanceOf(BankAccountNotFoundException.class)
                .hasMessageContaining("acc-src");

        verify(bankAccountRepository, never()).save(any(BankAccount.class));
        verifyNoInteractions(accountOperationRepository);
    }

    @Test
    @DisplayName("accountHistory should return the mapped ledger operations of the account")
    void accountHistoryShouldReturnMappedOperations() {
        AccountOperation debitOperation = buildOperation(1L, 50.0, OperationType.DEBIT, "Card payment");
        AccountOperation creditOperation = buildOperation(2L, 1500.0, OperationType.CREDIT, "Salary deposit");
        when(accountOperationRepository.findByBankAccountId(ACCOUNT_ID))
                .thenReturn(List.of(debitOperation, creditOperation));

        List<AccountOperationDTO> history = bankAccountService.accountHistory(ACCOUNT_ID);

        assertThat(history).hasSize(2);
        assertThat(history).extracting(AccountOperationDTO::getId).containsExactly(1L, 2L);
        assertThat(history).extracting(AccountOperationDTO::getType)
                .containsExactly(OperationType.DEBIT, OperationType.CREDIT);
        assertThat(history).extracting(AccountOperationDTO::getDescription)
                .containsExactly("Card payment", "Salary deposit");
        verify(accountOperationRepository).findByBankAccountId(ACCOUNT_ID);
    }

    @Test
    @DisplayName("accountHistory should return an empty list when the account has no operation")
    void accountHistoryShouldReturnEmptyListWhenNoOperationExists() {
        when(accountOperationRepository.findByBankAccountId(ACCOUNT_ID)).thenReturn(List.of());

        List<AccountOperationDTO> history = bankAccountService.accountHistory(ACCOUNT_ID);

        assertThat(history).isEmpty();
        verify(accountOperationRepository).findByBankAccountId(ACCOUNT_ID);
    }

    private BankAccount buildBankAccount(String id, double balance, Long customerId) {
        return BankAccount.builder()
                .id(id)
                .balance(balance)
                .createdAt(LocalDateTime.of(2026, 3, 14, 9, 30))
                .currency("EUR")
                .status(AccountStatus.ACTIVATED)
                .type(AccountType.CURRENT)
                .customerId(customerId)
                .build();
    }

    private CustomerDTO buildCustomer(Long id) {
        return CustomerDTO.builder()
                .id(id)
                .firstName("Jane")
                .lastName("Doe")
                .email("jane.doe@ebank.ai")
                .identityNumber("CIN" + id)
                .phoneNumber("+212600000000")
                .customerType("INDIVIDUAL")
                .status("ACTIVE")
                .createdAt(LocalDateTime.of(2026, 1, 10, 8, 0))
                .updatedAt(LocalDateTime.of(2026, 3, 1, 12, 15))
                .build();
    }

    private AccountOperation buildOperation(Long id, double amount, OperationType type, String description) {
        return AccountOperation.builder()
                .id(id)
                .amount(amount)
                .type(type)
                .description(description)
                .operationDate(LocalDateTime.of(2026, 3, 15, 10, 0))
                .build();
    }
}
