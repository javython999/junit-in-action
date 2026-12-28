package com.errday.junit.chapter3.part8;

public interface AccountManager {
    Account findAccountForUser(String userId);

    void updateAccount(Account account);
}
