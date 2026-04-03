package com.gezicoding.authenservice.exception;

import com.gezicoding.authenservice.constant.ErrorEnum;

/**
 * @description: 数据库异常
 * @author：戈梓闻 邮箱：hugin1_1@sina.com
 * @date: 2026/1/17
 */
public class DataBaseException extends RuntimeException{

    /**
     * 错误码
     */
    private final int code;

    /**
     * 构造函数
     * @param msg 错误信息
     */
    public DataBaseException(String msg) {
        super(msg);
        this.code = ErrorEnum.SUCCESS.getCode();
    }

    /**
     * 构造函数
     * @param errorEnum 错误枚举
     */
    public DataBaseException(ErrorEnum errorEnum) {
        super(errorEnum.getMessage());
        this.code = errorEnum.getCode();
    }

    /**
     * 构造函数
     * @param errorEnum 错误枚举
     * @param msg 错误信息
     */
    public DataBaseException(ErrorEnum errorEnum, String msg) {
        super(msg);
        this.code = errorEnum.getCode();
    }

    /**
     * 获取错误码
     * @return 错误码
     */
    public int getCode() {
        return code;
    }
}
