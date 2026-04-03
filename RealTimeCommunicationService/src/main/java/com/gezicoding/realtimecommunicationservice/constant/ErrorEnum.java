package com.gezicoding.realtimecommunicationservice.constant;

import lombok.Getter;

@Getter
public enum ErrorEnum {
    SUCCESS(200, "请求成功"),
    MESSAGE_FAILD(1020, "消息接受失败");

    private final int code;
    private final String message;

    ErrorEnum(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
