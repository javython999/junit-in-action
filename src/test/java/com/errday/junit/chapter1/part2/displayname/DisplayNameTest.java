package com.errday.junit.chapter1.part2.displayname;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * `@DisplayName` 애노테이션은 테스트 클래스, 테스트 메서드에 사용할 수 있다.
 * 테스트 목적을 알려 줄 수 있는 완전한 문장 수준으로 적는 것이 일반적이다.
 */
@DisplayName("Test class showing the @DisplayName annotation.")
public class DisplayNameTest {
    private Talk talk = new Talk();

    @Test
    @DisplayName("says hello.")
    void hello() {
        assertThat(talk.hello()).isEqualTo("Hello");
    }

    @Test
    @DisplayName("@DisplayName은 이모지도 사용 가능하다. 😊")
    void talk() {
        assertThat(talk.talk()).isEqualTo("Talk");
    }
}
