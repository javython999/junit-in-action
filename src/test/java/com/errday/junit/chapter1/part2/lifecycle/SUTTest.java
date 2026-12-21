package com.errday.junit.chapter1.part2.lifecycle;

import org.junit.jupiter.api.*;

import static org.assertj.core.api.Assertions.assertThat;

public class SUTTest {
    private static ResourceForAllTests resourceForAllTests;
    private SUT systemUnderTest;

    /**
     * `@BeforeAll` 애노테이션이 붙은 메서드는 전체 테스트가 실행되기 전에 한 번 실행된다.
     * `@BeforeAll` 애노테이션이 붙은 메서드는 테스트 클래스에 `@TestInstance(Lifecycle.PER_CLASS)` 없다면 정적(static)으로 선언해야 한다.
     */
    @BeforeAll
    static void setUpClass() {
        resourceForAllTests = new ResourceForAllTests("테스트를 위한 리소스");
    }

    /**
     * `@AfterAll` 애노테이션이 붙은 메서드는 전체 테스트가 실행된 후에 한 번 실행된다.
     * `@AfterAll` 애노테이션이 붙은 메서드는 테스트 클래스에 `@TestInstance(Lifecycle.PER_CLASS)` 없다면 정적(static)으로 선언해야 한다.
     */
    @AfterAll
    static void tearDownClass() {
        resourceForAllTests.close();
    }

    /**
     * `@BeforeEach` 애노테이션이 붙은 메서드는 각 테스트가 실행되기 전에 실행된다.
     */
    @BeforeEach
    void setUp() {
        systemUnderTest = new SUT("테스트 대상 시스템");
    }

    /**
     * `@AfterEach` 애노테이션이 붙은 메서드는 각 테스트가 실행된 후에 실행된다.
     */
    @AfterEach
    void tearDown() {
        systemUnderTest.close();
    }


    @Test
    void canReceiveRegularWork() {
        assertThat(systemUnderTest.canReceiveRegularWork()).isTrue();
    }

    @Test // 5
    void additionalWork() {
        assertThat(systemUnderTest.canReceiveAdditionalWork()).isFalse();
    }
}
