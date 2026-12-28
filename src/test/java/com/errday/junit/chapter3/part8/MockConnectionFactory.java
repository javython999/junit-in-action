package com.errday.junit.chapter3.part8;

import java.io.InputStream;

public class MockConnectionFactory implements ConnectionFactory {
    private InputStream inputStream;


    public MockConnectionFactory(InputStream inputStream) {
        this.inputStream = inputStream;
    }

    @Override
    public InputStream getData() {
        return inputStream;
    }
}
