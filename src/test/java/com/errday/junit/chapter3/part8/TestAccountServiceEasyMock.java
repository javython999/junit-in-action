package com.errday.junit.chapter3.part8;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.easymock.EasyMock.*;

class TestAccountServiceEasyMock {
    private AccountManager mockAccountManager;

    @BeforeEach
    public void setUp() {
        // createMock() 메서드를 호출하여 원하는 클래스의 모의 객체를 생성
        mockAccountManager = createMock("mockAccountManager", AccountManager.class);
    }

    @AfterEach
    public void tearDown() {
        // 기대에 대한 검증을 수행한다.
        verify(mockAccountManager);
    }

    @Test
    void transfer() {
        Account sender = new Account("1", 200L);
        Account beneficiary = new Account("2", 100L);

        // 기대를 정의한다.
        // 메서드 반환 타입이 void인 경우 모의 객체에서 간단하게 호출할 수 있다.
        mockAccountManager.updateAccount(sender);
        mockAccountManager.updateAccount(beneficiary);

        // 메서드가 어떤 객체든 반환할 때 expect()나 andReturn()을 사용한다.
        expect(mockAccountManager.findAccountForUser("1")).andReturn(sender);
        expect(mockAccountManager.findAccountForUser("2")).andReturn(beneficiary);

        // 기대 정의가 끝나면 replay를 호출한다.
        replay(mockAccountManager);

        AccountService accountService = new AccountService(mockAccountManager);
        accountService.transfer("1", "2", 50);

        assertThat(sender.getBalance()).isEqualTo(150L);
        assertThat(beneficiary.getBalance()).isEqualTo(150L);
    }
}