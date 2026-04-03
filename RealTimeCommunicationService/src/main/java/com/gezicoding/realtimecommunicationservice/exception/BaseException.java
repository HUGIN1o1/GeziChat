package com.gezicoding.realtimecommunicationservice.exception;


import lombok.Getter;

@Getter
public class BaseException extends RuntimeException{
    public BaseException() {
        super();
    }

    public BaseException (String msg) {
        super(msg);
    }
}
