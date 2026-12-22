package com.errday.junit.chapter1.part2.parameterized;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ParameterizedWithCsvSourceTest {
    private WordCounter wordCounter = new WordCounter();

    /**
     * `@ParameterizedTest`를 파라미터를 사용한 테스트임을 명시
     * `@CsvSource`를 사용하여 CSV 문자열을 파라미터로 제공함을 명시
     * 테스트 메서드 파라미터에 CSV 문자열의 첫 번째 열은 예상 결과이고, 두 번째 열은 문장임을 명시
     */
    @ParameterizedTest
    @CsvSource({"2, Unit testing", "3, JUnit in action", "4, Write solid Java code"})
    void wordsInSentence(int expected, String sentence) {
        assertEquals(expected, wordCounter.countWords(sentence));
    }
}
