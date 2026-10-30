package org.glsid.accountservice.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class OpenApiDocumentationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("GET /v3/api-docs should expose the account service OpenAPI metadata and every endpoint")
    void apiDocsShouldExposeAccountServiceMetadataAndEndpoints() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.openapi").exists())
                .andExpect(jsonPath("$.info.title").value("EBank-AI Account Service API"))
                .andExpect(jsonPath("$.info.version").value("v0.1.0-M1"))
                .andExpect(jsonPath("$.paths['/accounts']").exists())
                .andExpect(jsonPath("$.paths['/accounts/{id}']").exists())
                .andExpect(jsonPath("$.paths['/accounts/{accountId}/debit']").exists())
                .andExpect(jsonPath("$.paths['/accounts/{accountId}/credit']").exists())
                .andExpect(jsonPath("$.paths['/accounts/transfer']").exists())
                .andExpect(jsonPath("$.paths['/accounts/{accountId}/operations']").exists())
                .andExpect(jsonPath("$.tags[0].name").value("Bank Accounts"));
    }

    @Test
    @DisplayName("GET /swagger-ui.html should redirect to the Swagger UI entry point")
    void swaggerUiShouldBeExposed() throws Exception {
        mockMvc.perform(get("/swagger-ui.html"))
                .andExpect(status().is3xxRedirection());
    }
}
