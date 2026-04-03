package com.gezicoding.realtimecommunicationservice.constant;

import lombok.Getter;


@Getter
public enum TimeOutEnum {
    JWT_TIME_OUT("token out of time (hours)", "jwt", 2);

    private int timeOut;
    private final String name;
    private final String prefix;
    
    TimeOutEnum(String name, String prefix, int timeout) {
        this.prefix = prefix;
        this.name = name;
        this.timeOut = timeout;
    }
}
