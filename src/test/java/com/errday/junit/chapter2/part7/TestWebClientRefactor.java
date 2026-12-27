package com.errday.junit.chapter2.part7;

import com.errday.junit.chapter3.part7.StubHttpURLConnection;
import com.errday.junit.chapter3.part7.WebClient;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.net.*;

import static org.assertj.core.api.Assertions.assertThat;

public class TestWebClientRefactor {
    /**
     * 스텁으로 사용할 `StubStreamHandlerFactory` 객체를 설정한다.
     */
    @BeforeAll
    public static void setUp() {
        URL.setURLStreamHandlerFactory(new StubStreamHandlerFactory());
    }


    @Test
    void testGetContentOk() throws MalformedURLException {
        WebClient client = new WebClient();
        String content = client.getContent(URI.create("http://localhost:8081/").toURL());
        assertThat(content).isEqualTo("It works");
    }

    /**
     * `StubHttpURLConnection` 인스턴스를 반환한다.
     */
    private static class StubHttpURLStreamHandler extends URLStreamHandler {

        @Override
        protected URLConnection openConnection(URL url) {
            return new StubHttpURLConnection(url);
        }

    }

    /**
     * 또 다른 스텁인 `StubHttpURLConnection` 인스턴스를 반환한다.
     */
    private static class StubStreamHandlerFactory implements URLStreamHandlerFactory {


        @Override
        public URLStreamHandler createURLStreamHandler(String protocol) {
            return new StubHttpURLStreamHandler();
        }

    }
}
