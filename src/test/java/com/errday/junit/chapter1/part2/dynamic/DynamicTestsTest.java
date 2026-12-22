package com.errday.junit.chapter1.part2.dynamic;

import org.junit.jupiter.api.*;

import java.util.Arrays;
import java.util.Iterator;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.DynamicTest.dynamicTest;

public class DynamicTestsTest {
    private PositiveNumberPredicate predicate = new PositiveNumberPredicate();

    /**
     * 전체 테스트 시작전에 실행된다.
     */
    @BeforeAll
    static void setUpClass() {
        System.out.println("@BeforeAll method");
    }

    /**
     * 전체 테스트 종료 후에 실행된다.
     */
    @AfterAll
    static void tearDownClass() {
        System.out.println("@AfterAll method");
    }

    /**
     * `@TestFactory` 메서드가 실행되기 전에 실행된다.
     */
    @BeforeEach
    void setUp() {
        System.out.println("@BeforeEach method");
    }

    /**
     * `@TestFactory` 메서드가 실행 후에 실행된다.
     */
    @AfterEach
    void tearDown() {
        System.out.println("@AfterEach method");
    }

    @TestFactory
    Iterator<DynamicTest> positiveNumberPredicateTestCase() {
        return Arrays.asList(
            dynamicTest("negative number", () -> assertFalse(predicate.check(-1))),
            dynamicTest("zero", () -> assertFalse(predicate.check(0))),
            dynamicTest("positive number", () -> assertTrue(predicate.check(1)))
        ).iterator();
    }
}
