package com.errday.junit.chapter3.part8;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;

import static org.assertj.core.api.Assertions.assertThat;

public class TestWebClientFail {
    @Test
    void getContentOk() {
        MockInputStream inputStream = new MockInputStream();
        inputStream.setBuffer("It works");
        MockConnectionFactory mockConnectionFactory = new MockConnectionFactory(inputStream);

        WebClient2 client = new WebClient2();
        String content = client.getContent(mockConnectionFactory);

        assertThat(content).isEqualTo("It works");
        inputStream.verify();
    }

}
