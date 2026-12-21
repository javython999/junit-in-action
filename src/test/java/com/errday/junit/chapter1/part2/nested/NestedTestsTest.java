package com.errday.junit.chapter1.part2.nested;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

public class NestedTestsTest {
    private static final String FIRST_NAME = "John";
    private static final String LAST_NAME = "Doe";

    /**
     * NestedTestsTest와 BuilderTest는 중첩 테스트로 결합되어있다.
     */
    @Nested
    class BuilderTest {
        private String MIDDLE_NAME = "Michael";

        @Test
        void customBuilder() {
            LocalDate becomeCustomer = LocalDate.of(2026, 1, 1);

            Customer customer = Customer.builder(Gender.MALE, FIRST_NAME, LAST_NAME)
                    .middleName(MIDDLE_NAME)
                    .becomeCustomer(becomeCustomer).build();

            assertAll(() -> {
                assertThat(customer.getGender()).isEqualTo(Gender.MALE);
                assertThat(customer.getFirstName()).isEqualTo(FIRST_NAME);
                assertThat(customer.getMiddleName()).isEqualTo(MIDDLE_NAME);
                assertThat(customer.getLastName()).isEqualTo(LAST_NAME);
                assertThat(customer.getBecomeCustomer()).isEqualTo(becomeCustomer);
            });

        }
    }
}
