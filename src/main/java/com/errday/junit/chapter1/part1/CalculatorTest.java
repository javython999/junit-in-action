package com.errday.junit.chapter1.part1;

public class CalculatorTest {
    private int errors = 0;

    public void add() {
        Calculator calculator = new Calculator();
        double result = calculator.add(10, 50);
        if (result != 60) {
            throw new IllegalStateException("Bad result: " + result);
        }
    }

    public static void main(String[] args) {
        CalculatorTest test = new CalculatorTest();
        try {
            test.add();
        } catch (Throwable e) {
            test.errors++;
            e.printStackTrace();
        }

        if (test.errors > 0) {
            throw new IllegalStateException("Test failed with " + test.errors + " errors");
        }
    }
}
