package com.errday.junit.chapter1.part2.tags;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@Tag("repository")
public class CustomerRepositoryTest {
    private String CUSTOMER_NAME = "John Doe";
    private CustomerRepository customerRepository = new CustomerRepository();

    @Test
    void nonExistence() {
        boolean exists = customerRepository.contains(CUSTOMER_NAME);
        assertThat(exists).isFalse();
    }

    @Test
    void persistence() {
        customerRepository.persist(new Customer(CUSTOMER_NAME));
        boolean exists = customerRepository.contains(CUSTOMER_NAME);
        assertThat(exists).isTrue();
    }
}
