package com.errday.junit.chapter3.part8;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import java.util.PropertyResourceBundle;
import java.util.ResourceBundle;

public class DefaultAccountManager2 implements AccountManager {
    private Log log;
    private Configuration configuration;

    public DefaultAccountManager2() {
        this(LogFactory.getLog(DefaultAccountManager2.class), new DefaultConfiguration("technical"));
    }

    public DefaultAccountManager2(Log log, Configuration configuration) {
        this.log = log;
        this.configuration = configuration;
    }

    @Override
    public Account findAccountForUser(String userId) {
        log.debug("Getting account for user [" + userId + "]");
        configuration.getSql("FIND_ACCOUNT_FOR_USER");
        // some code logic to load a user account using JDBC
        return null;
    }

    @Override
    public void updateAccount(Account account) {

    }
}
