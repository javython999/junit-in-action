
package com.errday.junit.chapter3.part8;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;

// `@ExtendWith()`는 테스트 클래스나 테스트 메서드에 대한 확장을 등록하는 데 사용한다.
@ExtendWith(MockitoExtension.class)
class TestAccountServiceMockito {

    // 모의 객체를 만든다.
    @Mock
    private AccountManager mockAccountManager;

    @Test
    void transfer() {
        Account sender = new Account("1", 200L);
        Account beneficiary = new Account("2", 100L);

        // 테스트 메서드에서 모의 객체 메서드를 엄격하게 호출하지 못하도록 lenient 메서드를 사용한다.
        // lenient 메서드가 없다면 동일한 findAccountForUser 메서드에 대해 기대를 하나밖에 선언할 수 없는데, 현재는 두 개의 기대가 필요한 상황이다.
        // when 메서드를 사용하여 모의 객체가 수행할 동작을 기대한다.
        Mockito.lenient()
                .when(mockAccountManager.findAccountForUser("1"))
                .thenReturn(sender);

        Mockito.lenient()
                .when(mockAccountManager.findAccountForUser("2"))
                .thenReturn(beneficiary);

        AccountService accountService = new AccountService(mockAccountManager);
        accountService.transfer("1", "2", 50);

        assertThat(sender.getBalance()).isEqualTo(150L);
        assertThat(beneficiary.getBalance()).isEqualTo(150L);
    }
}