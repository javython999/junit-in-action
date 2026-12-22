package com.errday.junit.chapter1.part2.hamcrest;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.hamcrest.CoreMatchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasProperty;

public class HamcrestMatchersTest {
    private static String FIRST_NAME = "John";
    private static String LAST_NAME = "Smith";
    private static Customer CUSTOMER = new Customer(FIRST_NAME, LAST_NAME);

    @Test
    @DisplayName("Hamcrest is, anyOf, allOf 매처를 사용한 테스트")
    void hamcrestIs() {
        int price1 = 1;
        int price2 = 1;
        int price3 = 2;

        assertThat(1, is(price1));
        assertThat(1, anyOf(is(price1), is(price3)));
        assertThat(2, allOf(is(price1), is(price3)));
    }

    @Test
    @DisplayName("nullValue 매처를 사용한 테스트")
    void testNull() {
        assertThat(null, nullValue());
    }

    @Test
    @DisplayName("notNullValue 매처를 사용한 테스트")
    void testNotNull() {
        assertThat(CUSTOMER, notNullValue());
    }

    @Test
    @DisplayName("hasProperty 매처를 사용한 테스트")
    void testHasProperty() {
        assertThat(CUSTOMER, allOf(
                hasProperty("firstName"),
                hasProperty("lastName")
        ));
    }
}
