package com.errday.junit.chapter1.part2.parameterized;

public class WordCounter {
    public int countWords(String sentence) {
        return sentence.split(" ").length;
    }
}
