package org.glsid.accountservice.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI metadata published through the generated specification and Swagger UI.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI accountServiceOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("EBank-AI Account Service API")
                .version("v0.1.0-M1")
                .description("""
                        REST API of the EBank-AI Account Service.
                        Exposes bank account creation, balance consultation, ledger debit and credit
                        operations, fund transfers and account history. Account responses are enriched
                        with customer profiles retrieved from customer-service through OpenFeign, with
                        graceful degradation handled by a dedicated fallback factory.
                        """)
                .contact(new Contact()
                        .name("EBank-AI Engineering Team")
                        .email("support@ebank.ai")));
    }
}
