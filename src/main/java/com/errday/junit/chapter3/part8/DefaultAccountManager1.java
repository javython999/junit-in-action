package com.errday.junit.chapter3.part8;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import java.util.PropertyResourceBundle;
import java.util.ResourceBundle;

public class DefaultAccountManager1 implements AccountManager {
    private static final Log log = LogFactory.getLog(DefaultAccountManager1.class);


    @Override
    public Account findAccountForUser(String userId) {
        log.debug("Getting account for user [" + userId + "]");
        ResourceBundle bundle = PropertyResourceBundle.getBundle("technical");
        String sql = bundle.getString("FIND_ACCOUNT_FOR_USER");

        // some code logic to load a user account using JDBC
        return null;
    }

    @Override
    public void updateAccount(Account account) {

    }
}
