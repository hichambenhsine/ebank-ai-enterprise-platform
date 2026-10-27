package org.glsid.accountservice.client;

import org.glsid.accountservice.dto.CustomerDTO;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

@Component
public class CustomerRestClientFallbackFactory implements FallbackFactory<CustomerRestClient> {

    @Override
    public CustomerRestClient create(Throwable cause) {
        return new CustomerRestClient() {
            @Override
            public CustomerDTO findCustomerById(Long id) {
                return CustomerDTO.builder()
                        .id(id)
                        .firstName("Client")
                        .lastName("Not Available")
                        .email("support@ebank.ai")
                        .build();
            }
        };
    }
}