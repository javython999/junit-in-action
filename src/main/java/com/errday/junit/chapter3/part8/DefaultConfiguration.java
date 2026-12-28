package com.errday.junit.chapter3.part8;

public class DefaultConfiguration implements Configuration {
    public DefaultConfiguration(String configurationName) {

    }

    @Override
    public String getSql(String sqlString) {
        return "";
    }
}
