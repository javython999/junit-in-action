package com.errday.junit.chapter3.part8;

import java.io.InputStream;

public interface ConnectionFactory {
    InputStream getData() throws Exception;
}
