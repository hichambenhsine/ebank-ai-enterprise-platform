package org.glsid.accountservice.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI metadata configuration for the account-service REST API.
 */
@Configuration
public class OpenApiConfig {

    /**
     * Builds the OpenAPI descriptor exposed by springdoc.
     *
     * @return OpenAPI document with title, version, description, and contact information.
     */
    @Bean
    public OpenAPI accountServiceOpenAPI() {
        Contact contact = new Contact()
                .name("EBank Platform Team")
                .email("contact@ebank.ai");

        Info info = new Info()
                .title("Account Service REST API")
                .version("1.0.0")
                .description("Microservice responsible for managing bank accounts, balances, and customer data integration with Resilience4j fallback.")
                .contact(contact);

        return new OpenAPI().info(info);
    }
}
