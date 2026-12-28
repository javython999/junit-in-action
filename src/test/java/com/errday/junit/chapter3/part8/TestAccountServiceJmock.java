package com.errday.junit.chapter3.part8;

import org.jmock.Expectations;
import org.jmock.Mockery;
import org.jmock.junit5.JUnit5Mockery;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import static org.assertj.core.api.Assertions.assertThat;

class TestAccountServiceJmock {

    /**
     * JUnit 5에서는 프로그래밍 방식으로 확장을 등록할 수 있다.
     * JMock의 경우 `JUnit5Mockery` 인스턴스 필드에 `@RegisterExtension` 애노테이션을 추가하는 것으로 확장을 등록한다.
     */
    @RegisterExtension
    private Mockery context = new JUnit5Mockery();
    private AccountManager mockAccountManager;

    /**
     * 모의하기 위한 mockAccountManager 인스턴스 필드를 선언한다.
     */
    @BeforeEach
    void setUp() {
        mockAccountManager = context.mock(AccountManager.class);
    }

    @Test
    void transfer() {
        Account sender = new Account("1", 200L);
        Account beneficiary = new Account("2", 100L);

        // `Expectations` 객체를 생성하여 기대를 선언한다.
        context.checking(new Expectations() {
            {
                oneOf(mockAccountManager).findAccountForUser("1");
                will(returnValue(sender));
                oneOf(mockAccountManager).findAccountForUser("2");
                will(returnValue(beneficiary));

                oneOf(mockAccountManager).updateAccount(sender);
                oneOf(mockAccountManager).updateAccount(beneficiary);
            }
        });


        AccountService accountService = new AccountService(mockAccountManager);
        accountService.transfer("1", "2", 50);

        assertThat(sender.getBalance()).isEqualTo(150L);
        assertThat(beneficiary.getBalance()).isEqualTo(150L);
    }
}