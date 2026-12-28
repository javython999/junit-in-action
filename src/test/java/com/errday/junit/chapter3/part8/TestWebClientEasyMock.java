package com.errday.junit.chapter3.part8;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.InputStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.easymock.EasyMock.*;

public class TestWebClientEasyMock {
    private ConnectionFactory connectionFactory;
    private InputStream inputStream;

    @BeforeEach
    void setUp() {
        connectionFactory = createMock("connectionFactory", ConnectionFactory.class);
        inputStream = createMock("inputStream", InputStream.class);
    }

    @AfterEach
    void tearDown() {
        verify(connectionFactory);
        verify(inputStream);
    }

    @Test
    void getContentOk() throws Exception {
        expect(connectionFactory.getData()).andReturn(inputStream);
        expect(inputStream.read(isA(byte[].class))).andAnswer(() -> {
            byte[] data = "Works!".getBytes();
            System.arraycopy(data, 0, (byte[]) getCurrentArguments()[0], 0, data.length);
            return data.length;
        });
        expect(inputStream.read(isA(byte[].class))).andReturn(-1);

        inputStream.close();

        replay(connectionFactory);
        replay(inputStream);

        WebClient2 client = new WebClient2();
        String content = client.getContent(connectionFactory);

        assertThat(content).isEqualTo("Works!");
    }

}
