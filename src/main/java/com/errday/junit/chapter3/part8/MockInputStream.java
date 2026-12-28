package com.errday.junit.chapter3.part8;

import java.io.IOException;
import java.io.InputStream;

public class MockInputStream extends InputStream {
    private String buffer;
    private int position = 0;
    private int closeCount = 0;

    public void setBuffer(String buffer) {
        this.buffer = buffer;
    }

    /**
     * read 메서드가 반환해야 하는 내용을 모의했다.
     */
    @Override
    public int read() throws IOException {
        if (position == this.buffer.length()) {
            return -1;
        }

        return buffer.charAt(position++);
    }

    /**
     * close 메서드가 호출된 횟수를 센다.
     * @throws IOException
     */
    public void close() throws IOException {
        closeCount++;
        super.close();
    }

    public void verify() throws AssertionError {
        if (closeCount != 1) {
            throw new AssertionError("close() was not called exactly once");
        }
    }
}
