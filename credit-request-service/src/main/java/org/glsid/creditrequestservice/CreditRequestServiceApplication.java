package org.glsid.creditrequestservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * Bootstrap class for the credit-request-service microservice.
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
public class CreditRequestServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(CreditRequestServiceApplication.class, args);
    }

}
