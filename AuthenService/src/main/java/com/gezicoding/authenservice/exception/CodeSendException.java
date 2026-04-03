package com.gezicoding.authenservice.exception;

import com.gezicoding.authenservice.constant.ErrorEnum;

/**
 * @description:
 * @author：戈梓闻 邮箱：hugin1_1@sina.com
 * @date: 2026/1/22
 */
public class CodeSendException extends Exception{

    /**
     * 错误码
     */
    private final int code;

    /**
     * 构造函数
     * @param msg 错误信息
     */
    public CodeSendException(String msg) {
        super(msg);
        code = ErrorEnum.CODE_ERROR.getCode();
    }

    /**
     * 构造函数
     * @param errorEnum 错误枚举
     */
    public CodeSendException(ErrorEnum errorEnum) {
        super(errorEnum.getMessage());
        code = errorEnum.getCode();
    }

    /**
     * 获取错误码
     * @return 错误码
     */
    public int getCode() {
        return code;
    }
}
