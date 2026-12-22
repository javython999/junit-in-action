package com.errday.junit.chapter1.part2.parameterized;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ParameterizedWithCsvFileSourceTest {
    private WordCounter wordCounter = new WordCounter();

    /**
     * `@ParameterizedTest`를 파라미터를 사용한 테스트임을 명시
     * `@CsvFileSource` 애노테이션을 사용하여 classpath에 있는 csv 파일을 파라미터의 소스로 사용할 수 있다.
     */
    @ParameterizedTest
    @CsvFileSource(resources = "/word_counter.csv")
    void wordsInSentence(int expected, String sentence) {
        assertEquals(expected, wordCounter.countWords(sentence));
    }
}
