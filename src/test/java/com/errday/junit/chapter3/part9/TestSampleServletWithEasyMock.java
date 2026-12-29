package com.errday.junit.chapter3.part9;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import static org.assertj.core.api.Assertions.assertThat;
import static org.easymock.EasyMock.*;

public class TestSampleServletWithEasyMock {
    private SampleServlet servlet;
    private HttpServletRequest mockHttpServletRequest;
    private HttpSession mockHttpSession;

    @BeforeEach
    void setUp() {
        servlet = new SampleServlet();
        mockHttpServletRequest = createStrictMock(HttpServletRequest.class);
        mockHttpSession = createStrictMock(HttpSession.class);
    }

    @AfterEach
    void tearDown() {
        // verify를 호출해 모의 객체가 사전에 정의한 모든 기대를 만족했는지 검증한다.
        verify(mockHttpServletRequest);
        verify(mockHttpSession);
    }

    @Test
    void isAuthenticatedAuthenticated() {
        // EasyMock API를 사용해 기대를 선언한다.
        expect(mockHttpServletRequest.getSession(eq(false)))
                .andReturn(mockHttpSession);

        expect(mockHttpSession.getAttribute(eq("authenticated")))
                .andReturn("true");

        // replay를 호출해 선언을 완료한다.
        replay(mockHttpServletRequest);
        replay(mockHttpSession);

        assertThat(servlet.isAuthenticated(mockHttpServletRequest)).isTrue();
    }

    @Test
    void isAuthenticatedNotAuthenticated() {
        expect(mockHttpSession.getAttribute(eq("authenticated")))
                .andReturn("false");

        expect(mockHttpServletRequest.getSession(eq(false)))
                .andReturn(mockHttpSession);

        replay(mockHttpSession);
        replay(mockHttpServletRequest);

        assertThat(servlet.isAuthenticated(mockHttpServletRequest)).isFalse();
    }

    @Test
    void isAuthenticatedNoSession() {
        expect(mockHttpServletRequest.getSession(eq(false)))
                .andReturn(null);

        replay(mockHttpServletRequest);
        replay(mockHttpSession);

        assertThat(servlet.isAuthenticated(mockHttpServletRequest)).isFalse();
    }
}
