package com.errday.junit.chapter1.part1;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;


class CalculatorTest {
    @Test
    void add() {
        Calculator calculator = new Calculator();
        double result = calculator.add(10, 50);
        assertThat(result).isEqualTo(60);
    }
}