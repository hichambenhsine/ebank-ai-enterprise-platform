package org.glsid.auditnotificationservice.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI metadata configuration for the audit-notification-service REST API.
 */
@Configuration
public class OpenApiConfig {

    /**
     * Builds the OpenAPI descriptor exposed by springdoc.
     *
     * @return OpenAPI document with title, version, description, and contact information.
     */
    @Bean
    public OpenAPI auditNotificationServiceOpenAPI() {
        Contact contact = new Contact()
                .name("EBank Platform Team")
                .email("contact@ebank.ai");

        Info info = new Info()
                .title("Audit & Notification Service REST API")
                .version("1.0.0")
                .description("Microservice responsible for asynchronous event auditing, immutable trail persistence, and real-time customer notification tracking via Kafka.")
                .contact(contact);

        return new OpenAPI().info(info);
    }
}
