package org.glsid.accountservice.client;

import org.glsid.accountservice.dto.CustomerDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

/**
 * Declarative OpenFeign HTTP client to communicate with customer-service.
 */
@FeignClient(
        name = "CUSTOMER-SERVICE",
        url = "http://localhost:8081",
        fallbackFactory = CustomerRestClientFallbackFactory.class
)
public interface CustomerRestClient {

    @GetMapping("/api/customers/{id}")
    CustomerDTO findCustomerById(@PathVariable("id") Long id);
}
