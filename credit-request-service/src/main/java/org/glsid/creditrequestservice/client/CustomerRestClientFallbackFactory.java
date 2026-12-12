package org.glsid.creditrequestservice.client;

import lombok.extern.slf4j.Slf4j;
import org.glsid.creditrequestservice.dto.CustomerDTO;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/**
 * Resilience4j fallback factory providing degraded customer data when customer-service is unavailable.
 */
@Component
@Slf4j
public class CustomerRestClientFallbackFactory implements FallbackFactory<CustomerRestClient> {

    @Override
    public CustomerRestClient create(Throwable cause) {
        log.error("Customer service communication failed: {}", cause.getMessage());

        return new CustomerRestClient() {
            @Override
            public CustomerDTO findCustomerById(Long id) {
                return CustomerDTO.builder()
                        .id(id)
                        .firstName("Customer")
                        .lastName("Unavailable (Fallback)")
                        .email("unavailable@ebank.ai")
                        .build();
            }
        };
    }
}
