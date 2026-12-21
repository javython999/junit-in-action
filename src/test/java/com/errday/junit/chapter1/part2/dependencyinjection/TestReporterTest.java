package com.errday.junit.chapter1.part2.dependencyinjection;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestReporter;

import java.util.HashMap;

public class TestReporterTest {
    @Test
    void reportSingleValue(TestReporter testReporter) {
        testReporter.publishEntry("single value");
    }

    @Test
    void reportKeyValuePair(TestReporter testReporter) {
        testReporter.publishEntry("key", "value");
    }

    @Test
    void reportMultipleValues(TestReporter testReporter) {
        HashMap<String, String> values = new HashMap<>();
        values.put("user", "john");
        values.put("password", "secret");
        testReporter.publishEntry(values);
    }
}
