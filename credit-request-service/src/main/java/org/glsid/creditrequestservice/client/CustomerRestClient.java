package org.glsid.creditrequestservice.client;

import org.glsid.creditrequestservice.dto.CustomerDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Declarative OpenFeign client used to validate and enrich customer data from customer-service.
 */
@FeignClient(name = "customer-service", fallbackFactory = CustomerRestClientFallbackFactory.class)
public interface CustomerRestClient {

    @GetMapping("/api/customers/{id}")
    CustomerDTO findCustomerById(@PathVariable("id") Long id);
}
