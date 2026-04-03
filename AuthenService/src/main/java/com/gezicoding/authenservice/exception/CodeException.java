package com.gezicoding.authenservice.exception;

import com.gezicoding.authenservice.constant.ErrorEnum;

/**
 * @description:
 * @author：戈梓闻 邮箱：hugin1_1@sina.com
 * @date: 2026/1/17
 */
public class CodeException extends RuntimeException {

    private final int code;

    public CodeException(String msg) {
        super(msg);
        this.code = ErrorEnum.SUCCESS.getCode();
    }

    public CodeException(ErrorEnum errorEnum) {
        super(errorEnum.getMessage());
        this.code = errorEnum.getCode();
    }

    public CodeException(ErrorEnum errorEnum, String msg) {
        super(msg);
        this.code = errorEnum.getCode();
    }

    public int getCode() {
        return code;
    }
}
