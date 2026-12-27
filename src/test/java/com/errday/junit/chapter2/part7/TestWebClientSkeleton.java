package com.errday.junit.chapter2.part7;

import com.errday.junit.chapter3.part7.WebClient;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.net.MalformedURLException;
import java.net.URI;

import static org.assertj.core.api.Assertions.assertThat;

public class TestWebClientSkeleton {
    @BeforeEach
    public void setUp() {
        // Jetty 서버 시작
        // http://localhost:8081/testGetContentOK 경로로 접근시 "It works"를 반환하도록 설정한다.
    }

    @AfterEach
    public void teatDown() {
        // Jetty 서버 종료
    }

    @Test
    @Disabled(value = "단순한 테스트 스켈레톤이므로 현재 이 테스트를 실행하면 실패한다.")
    void testGetContentOk() throws MalformedURLException {
        WebClient webClient = new WebClient();
        String workingContent = webClient.getContent(URI.create("http://localhost:8081/testGetContentOK").toURL());
        assertThat(workingContent).isEqualTo("It works");
    }
}
