package com.errday.junit.chapter1.part2.assertions;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

public class AssertAllTest {
    @Test
    @DisplayName("기본적으로 테스트 대상 시스템은 검증하지 않는다.")
    void testSystemNotverified() {
        SUT systemUnderTest = new SUT("target system");

        assertAll("테스트 대상 시스템을 검증하지 않았는지 확인",
                () -> assertThat(systemUnderTest.getSystemName()).isEqualTo("target system"),
                () -> assertThat(systemUnderTest.isVerified()).isFalse()
        );

    }

    @Test
    @DisplayName("테스트 대상 시스템을 검증한다.")
    void testSystemUnderVerification1() {
        SUT systemUnderTest = new SUT("target system");
        systemUnderTest.verify();

        assertAll("테스트 대상 시스템을 검증했는지 확인",
                () -> assertThat(systemUnderTest.getSystemName()).isEqualTo("target system"),
                () -> assertThat(systemUnderTest.isVerified()).isTrue()
        );
    }

    @Test
    @DisplayName("테스트 대상 시스템을 검증한다.")
    void testSystemUnderVerification2() {
        SUT systemUnderTest = new SUT("target system");
        systemUnderTest.verify();

        assertTrue(systemUnderTest.isVerified(), "테스트 대상 시스템을 검증했는지 확인");
    }

    @Test
    @DisplayName("테스트 대상 시스템을 검증하지 않았다")
    void testSystemNotUnderVerification3() {
        SUT systemUnderTest = new SUT("테스트 대상 시스템");

        assertFalse(systemUnderTest.isVerified(), "테스트 대상 시스템을 검증하지 않았는지 확인");
    }

    @Test
    @DisplayName("테스트 대상 시스템은 현재 작업이 없다")
    void testNoJob() {
        SUT systemUnderTest = new SUT("테스트 대상 시스템");

        assertNull(systemUnderTest.getCurrentJob(), "테스트 대상 시스템은 현재 작업이 없는지 확인");
    }

}
