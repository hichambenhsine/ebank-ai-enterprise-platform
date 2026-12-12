package org.glsid.auditnotificationservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * Bootstrap class for the audit-notification-service microservice.
 */
@SpringBootApplication
@EnableDiscoveryClient
public class AuditNotificationServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuditNotificationServiceApplication.class, args);
    }

}
