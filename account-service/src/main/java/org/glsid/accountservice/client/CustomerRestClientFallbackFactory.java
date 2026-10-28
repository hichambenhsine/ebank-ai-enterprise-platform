package org.glsid.accountservice.client;

import lombok.extern.slf4j.Slf4j;
import org.glsid.accountservice.dto.CustomerDTO;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/**
 * Graceful degradation component activated when customer-service is unreachable or too slow.
 * It keeps every fault tolerance concern outside the domain service layer.
 */
@Component
@Slf4j
public class CustomerRestClientFallbackFactory implements FallbackFactory<CustomerRestClient> {

    @Override
    public CustomerRestClient create(Throwable cause) {
        return new CustomerRestClient() {
            @Override
            public CustomerDTO findCustomerById(Long id) {
                log.error("Failed to communicate with customer-service (findCustomerById/{}): {}", id, cause.getMessage());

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
