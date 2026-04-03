package com.gezicoding.messageservice.constant;

/**
 * @description: 会话类型
 * @author：hugin1_1 邮箱：hugin1_1@sina.com
 * @date: 2025/12/10
 */
public enum SessionType {

    /**
     * 单聊：1
     * 群聊：2
     */
    SINGLE(1),
    GROUP(2);
    private final int value;

    SessionType(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }
}
