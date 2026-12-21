package com.errday.junit.chapter1.part2.tags;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("individual")
public class CustomerTest {
    private String CUSTOMER_NAME = "John Doe";

    @Test
    void customer() {
        Customer customer = new Customer(CUSTOMER_NAME);
        Assertions.assertThat(customer.getName()).isEqualTo(CUSTOMER_NAME);
    }
}
