package com.errday.junit.chapter3.part8;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;

import static org.assertj.core.api.Assertions.*;

public class TestWebClientMock {
    @Test
    void getContentOk() throws MalformedURLException {
        MockHttpURLConnection mockHttpURLConnection = new MockHttpURLConnection();
        mockHttpURLConnection.setExpectedInputStream(new ByteArrayInputStream("It works".getBytes()));

        TestableWebClient client = new TestableWebClient();
        client.setHttpURLConnection(mockHttpURLConnection);
        String content = client.getContent(URI.create("http://localhost").toURL());

        assertThat(content).isEqualTo("It works");
    }

    private class TestableWebClient extends WebClient1 {
        private HttpURLConnection connection;

        public void setHttpURLConnection(HttpURLConnection connection) {
            this.connection = connection;
        }

        public HttpURLConnection createHttpURLConnection(URL url)
                throws IOException {
            return this.connection;
        }
    }
}
