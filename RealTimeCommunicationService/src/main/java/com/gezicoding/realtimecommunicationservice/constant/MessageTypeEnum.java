package com.gezicoding.realtimecommunicationservice.constant;

import lombok.Getter;

/**
 * @description: 消息类型枚举类
 * @author：hugin1_1 邮箱：hugin1_1@sina.com
 * @date: 2026/3/11
 */
@Getter
public enum MessageTypeEnum {
    ACK(1),
    LOGOUT(2),
    HEART_BEAT(5),
    ILLEGAL(999);
    
    private final Integer code;
    MessageTypeEnum(Integer code ) {
        this.code = code;
    }

    /**
     * @param type
     * @return MessageTypeEnum 返回对应枚举类
     */
    public static MessageTypeEnum of(Integer type) {
        switch (type){
            case 1:
                return ACK;
            case 2:
                return LOGOUT;
            case 5:
                return HEART_BEAT;
            default:
                return ILLEGAL;
        }
    }
}
