package com.errday.junit.chapter3.part8;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;

import static org.assertj.core.api.Assertions.assertThat;

public class TestWebClient {
    @Test
    void getContentOk() {
        MockConnectionFactory mockConnectionFactory = new MockConnectionFactory(new ByteArrayInputStream("It works".getBytes()));

        WebClient2 client = new WebClient2();
        String content = client.getContent(mockConnectionFactory);

        assertThat(content).isEqualTo("It works");
    }

}
