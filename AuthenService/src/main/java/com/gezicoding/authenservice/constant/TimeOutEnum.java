package com.gezicoding.authenservice.constant;

import lombok.Getter;

@Getter
public enum TimeOutEnum {

    JWT_TIME_OUT("token out of time (hours)", "jwt", 360),
    CODE_TIME_OUT("code time out (minues)", "sms:code", 180);
    private int timeOut;
    private final String name;
    private final String prefix;
    

    TimeOutEnum(String name, String prefix, int timeout) {
        this.prefix = prefix;
        this.name = name;
        this.timeOut = timeout;
    }
}
