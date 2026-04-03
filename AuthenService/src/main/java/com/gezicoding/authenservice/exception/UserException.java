package com.gezicoding.authenservice.exception;

import com.gezicoding.authenservice.constant.ErrorEnum;

/**
 * @description: 用户错误
 * @author：戈梓闻 邮箱：hugin1_1@sina.com
 * @date: 2026/1/17
 */
public class UserException extends RuntimeException{

    private final int code;

    public UserException(String msg) {
        super(msg);
        this.code = ErrorEnum.SUCCESS.getCode();
    }

    public UserException(ErrorEnum errorEnum) {
        super(errorEnum.getMessage());
        this.code = errorEnum.getCode();
    }

    public UserException(ErrorEnum errorEnum, String msg) {
        super(msg);
        this.code = errorEnum.getCode();
    }

    public int getCode() {
        return code;
    }
}
