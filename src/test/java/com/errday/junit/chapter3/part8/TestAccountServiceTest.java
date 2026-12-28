package com.errday.junit.chapter3.part8;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TestAccountServiceTest {
    @Test
    void transfer() {
        Account sender = new Account("1", 200L);
        Account beneficiary = new Account("2", 100L);

        MockAccountManager manager = new MockAccountManager();
        manager.addAccount("1", sender);
        manager.addAccount("2", beneficiary);

        AccountService accountService = new AccountService(manager);
        accountService.transfer("1", "2", 50);

        assertThat(sender.getBalance()).isEqualTo(150L);
        assertThat(beneficiary.getBalance()).isEqualTo(150L);
    }
}