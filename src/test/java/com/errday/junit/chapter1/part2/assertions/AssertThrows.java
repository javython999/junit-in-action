package com.errday.junit.chapter1.part2.assertions;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class AssertThrows {
    private SUT systemUnderTest = new SUT("테스트 대상 시스템");

    @Test
    @DisplayName("예외가 발생하는지 검증한다.")
    void expectedException() {
        Assertions.assertThatThrownBy(() -> systemUnderTest.run()).isInstanceOf(NoJobException.class);
    }

    @Test
    @DisplayName("예외가 발생하고 예외에 대한 참조가 유지되는지 검증한다.")
    void catchException() {
        Throwable thrown = Assertions.catchThrowable(() -> systemUnderTest.run());
        Assertions.assertThat(thrown.getMessage()).isEqualTo("실행할 작업이 없습니다!");
    }
}
