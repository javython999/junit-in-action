package com.errday.junit.chapter3.part8;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.InputStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class TestWebClientMockito {

    @Mock
    private ConnectionFactory connectionFactory;

    @Mock
    private InputStream inputStream;

    @Test
    void getContentOk() throws Exception {
        when(connectionFactory.getData()).thenReturn(inputStream);
        when(inputStream.read(any(byte[].class))).thenAnswer(inv -> {
            byte[] data = "Works!".getBytes();
            System.arraycopy(data, 0, inv.getArgument(0, byte[].class), 0, data.length);
            return data.length;
        }).thenReturn(-1);


        WebClient2 client = new WebClient2();
        String content = client.getContent(connectionFactory);

        assertThat(content).isEqualTo("Works!");
    }

}
