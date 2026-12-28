package com.errday.junit.chapter3.part8;

import org.jmock.Expectations;
import org.jmock.Mockery;
import org.jmock.api.Invocation;
import org.jmock.junit5.JUnit5Mockery;
import org.jmock.lib.action.CustomAction;
import org.jmock.lib.legacy.ClassImposteriser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import java.io.IOException;
import java.io.InputStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class TestWebClientJmock {
    @RegisterExtension
    private Mockery context = new JUnit5Mockery() {
        {
            setImposteriser(ClassImposteriser.INSTANCE);
        }
    };

    @Test
    void getContentOk() throws Exception {
        ConnectionFactory mockConnectionFactory = context.mock(ConnectionFactory.class);
        InputStream mockStream = context.mock(InputStream.class);

        context.checking(new Expectations() {
            {
                oneOf(mockConnectionFactory).getData();
                will(returnValue(mockStream));

                oneOf(mockStream).read(with(any(byte[].class)));
                will(new CustomAction("buffer 채우기") {
                    @Override
                    public Object invoke(Invocation invocation) {
                        byte[] data = "Works!".getBytes();
                        System.arraycopy(data, 0, (byte[]) invocation.getParameter(0), 0, data.length);
                        return data.length;
                    }
                });
                oneOf(mockStream).read(with(any(byte[].class)));
                will(returnValue(-1));

                oneOf(mockStream).close();
            }
        });

        WebClient2 client = new WebClient2();
        String content = client.getContent(mockConnectionFactory);

        assertThat(content).isEqualTo("Works!");
    }

    @Test
    void testGetContentCannotCloseInputStream() throws Exception {
        ConnectionFactory mockConnectionFactory = context.mock(ConnectionFactory.class);
        InputStream mockStream = context.mock(InputStream.class);

        context.checking(new Expectations() {
            {
                oneOf(mockConnectionFactory).getData();
                will(returnValue(mockStream));
                oneOf(mockStream).read(with(any(byte[].class)));
                will(returnValue(-1));
                oneOf(mockStream).close();
                will(throwException(new IOException("cannot close")));
            }
        });

        WebClient2 client = new WebClient2();

        assertThatThrownBy(() -> client.getContent(mockConnectionFactory))
                .isInstanceOf(RuntimeException.class)
                .hasCauseInstanceOf(IOException.class);
    }
}
