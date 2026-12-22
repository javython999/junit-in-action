package com.errday.junit.chapter1.part2.parameterized;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ParameterizedWithEnumSourceTest {
    private WordCounter wordCounter = new WordCounter();

    /**
     * `@ParameterizedTest`를 파라미터를 사용한 테스트임을 명시
     * `@EnumSource`의 대상을 Sentences enum 클래스로 지정
     */
    @ParameterizedTest
    @EnumSource(Sentences.class)
    void wordsInSentence(Sentences sentences) {
        assertEquals(3, wordCounter.countWords(sentences.value()));
    }

    /**
     * `@ParameterizedTest`를 파라미터를 사용한 테스트임을 명시
     * `@EnumSource`의 대상을 Sentences enum 클래스로 지정 및 인스턴스를 JUNIT_IN_ACTION, THREE_PARAMETERS로 한정
     */
    @ParameterizedTest
    @EnumSource(value = Sentences.class, names = {"JUNIT_IN_ACTION", "THREE_PARAMETERS"})
    void selectedWordsInSentence(Sentences sentences) {
        assertEquals(3, wordCounter.countWords(sentences.value()));
    }

    /**
     * `@ParameterizedTest`를 파라미터를 사용한 테스트임을 명시
     * `@EnumSource`의 대상을 Sentences enum 클래스로 지정 및 전달할 인스턴스 중 THREE_PARAMETERS를 제외
     */
    @ParameterizedTest
    @EnumSource(value = Sentences.class, mode = EnumSource.Mode.EXCLUDE, names = {"THREE_PARAMETERS"})
    void excludeWordsInSentence(Sentences sentences) {
        assertEquals(3, wordCounter.countWords(sentences.value()));
    }

    enum Sentences {
        JUNIT_IN_ACTION("JUnit in Action"),
        SOME_PARAMETERS("Check some parameters"),
        THREE_PARAMETERS("Check three parameters");

        private final String sentence;

        Sentences(String sentence) {
            this.sentence = sentence;
        }

        public String value() {
            return sentence;
        }
    }
}
