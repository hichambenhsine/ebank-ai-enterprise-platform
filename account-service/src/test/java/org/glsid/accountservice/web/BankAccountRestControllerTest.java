package org.glsid.accountservice.web;

import org.glsid.accountservice.dto.BankAccountResponseDTO;
import org.glsid.accountservice.dto.CustomerDTO;
import org.glsid.accountservice.enums.AccountType;
import org.glsid.accountservice.service.BankAccountService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = BankAccountRestController.class)
class BankAccountRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BankAccountService bankAccountService;

    @Test
    @DisplayName("GET /api/accounts/ACC-100 - Should return 200 OK with account details")
    void getAccount_ShouldReturnAccount() throws Exception {
        // Given
        CustomerDTO customer = CustomerDTO.builder()
                .id(1L)
                .firstName("Mohamed")
                .lastName("Youssfi")
                .email("med@gmail.com")
                .build();

        BankAccountResponseDTO responseDTO = BankAccountResponseDTO.builder()
                .id("ACC-100")
                .balance(5000.0)
                .type(AccountType.CURRENT)
                .customer(customer)
                .build();

        given(bankAccountService.getBankAccount("ACC-100")).willReturn(responseDTO);

        // When & Then
        mockMvc.perform(get("/accounts/ACC-100")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("ACC-100"))
                .andExpect(jsonPath("$.balance").value(5000.0))
                .andExpect(jsonPath("$.type").value("CURRENT"))
                .andExpect(jsonPath("$.customer.id").value(1))
                .andExpect(jsonPath("$.customer.firstName").value("Mohamed"))
                .andExpect(jsonPath("$.customer.lastName").value("Youssfi"));
    }

    @Test
    @DisplayName("GET /api/accounts - Should return list of all bank accounts")
    void getAllAccounts_ShouldReturnAccountList() throws Exception {
        // Given
        BankAccountResponseDTO firstAccount = BankAccountResponseDTO.builder()
                .id("ACC-100")
                .balance(5000.0)
                .type(AccountType.CURRENT)
                .build();

        BankAccountResponseDTO secondAccount = BankAccountResponseDTO.builder()
                .id("ACC-200")
                .balance(12000.0)
                .type(AccountType.SAVINGS)
                .build();

        given(bankAccountService.listBankAccounts()).willReturn(List.of(firstAccount, secondAccount));

        // When & Then
        mockMvc.perform(get("/accounts")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value("ACC-100"))
                .andExpect(jsonPath("$[0].balance").value(5000.0))
                .andExpect(jsonPath("$[0].type").value("CURRENT"))
                .andExpect(jsonPath("$[1].id").value("ACC-200"))
                .andExpect(jsonPath("$[1].balance").value(12000.0))
                .andExpect(jsonPath("$[1].type").value("SAVINGS"));
    }
}
