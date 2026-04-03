package com.gezicoding.authenservice.constant;

import lombok.Getter;

/**
 * @description: 错误枚举类
 * @author：hugin1_1 邮箱：hugin1_1@sina.com
 * @date: 2026/1/17
 */
@Getter
public enum ErrorEnum {


    /**
     * 200 成功
     * 40001 注册失败
     * 492773 验证码发送错误或邮箱已经被注册！
     * 40392 数据库错误
     * 3800 验证码错误
     * 50000 系统内部异常
     * 
     */
    SUCCESS(200, "请求成功"),
    REGINTER_ERROR(40001, "注册失败"),
    CODE_SEND_ERROR(492773, "验证码发送错误或邮箱已经被注册！"),
    DATABASE_ERROR(40392, "数据库错误"),
    CODE_ERROR(3800, "验证码错误"),
    LOGIN_ERROR(3801, "登录失败"),
    LOGIN_CODE_ERROR(3802, "验证码错误/请求过期"),
    NOT_USER_ERROR(4916,"用户不存在"),
    SYSTEM_ERROR(50000, "系统内部异常");
    private final int code;
    private final String message;

    ErrorEnum(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
