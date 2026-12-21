package com.errday.junit.chapter1.part2.disabled;

import com.errday.junit.chapter1.part2.lifecycle.SUT;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * `@Disabled` 애노테이션은 테스트 클래스나 테스트 메서드에서 사용할 수 있다.
 * @Disabled를 붙인 테스트 클래스나 테스트 메서드는 비활성화되므로 테스트가 실행되지 않는다.
 */
@Disabled("기능 개발 중")
public class DisabledTest {
    private SUT systemUnderTest = new SUT("target system");

    @Test
    @Disabled
    void regularWork() {
        assertThat(systemUnderTest.canReceiveRegularWork()).isTrue();
    }

    @Test
    @Disabled("기능 개발 중")
    void additionalWork() {
        assertThat(systemUnderTest.canReceiveAdditionalWork()).isFalse();
    }
}
