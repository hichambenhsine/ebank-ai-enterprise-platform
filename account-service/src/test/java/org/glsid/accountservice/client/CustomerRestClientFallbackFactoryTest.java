package org.glsid.accountservice.client;

import org.glsid.accountservice.dto.CustomerDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CustomerRestClientFallbackFactoryTest {

    private final CustomerRestClientFallbackFactory fallbackFactory = new CustomerRestClientFallbackFactory();

    @Test
    @DisplayName("create should return a fallback client exposing an unavailable customer placeholder")
    void createShouldReturnFallbackClientWithPlaceholderCustomer() {
        CustomerRestClient fallbackClient = fallbackFactory.create(new RuntimeException("Connection refused"));

        CustomerDTO customer = fallbackClient.findCustomerById(42L);

        assertThat(customer.getId()).isEqualTo(42L);
        assertThat(customer.getFirstName()).isEqualTo("Customer");
        assertThat(customer.getLastName()).isEqualTo("Unavailable (Fallback)");
        assertThat(customer.getEmail()).isEqualTo("unavailable@ebank.ai");
    }

    @Test
    @DisplayName("findCustomerById should propagate the requested identifier for every degraded call")
    void findCustomerByIdShouldPropagateRequestedIdentifier() {
        CustomerRestClient fallbackClient = fallbackFactory.create(new IllegalStateException("Timeout"));

        CustomerDTO first = fallbackClient.findCustomerById(1L);
        CustomerDTO second = fallbackClient.findCustomerById(999L);

        assertThat(first.getId()).isEqualTo(1L);
        assertThat(second.getId()).isEqualTo(999L);
        assertThat(first.getLastName()).isEqualTo("Unavailable (Fallback)");
        assertThat(second.getPhoneNumber()).isNull();
    }
}
