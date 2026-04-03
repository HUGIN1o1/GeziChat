package com.gezicoding.realtimecommunicationservice.constant;

public enum MessageType {

    /**
     * 文字消息
     * 图片消息
     * 文件消息
     * 视频消息
     * 红包消息
     * 表情消息
     */
    TEXT_MESSGE(1),
    PICTURE_MESSAGE(2),
    FILE_MESSAGE(3),
    VIDEO_MESSAGE(4),
    RED_POCKET_MESSAGE(5),
    EMOTION_MESSAGE(6);

    private Integer code;

    MessageType(Integer code) {
        this.code = code;
    }

    public static MessageType fromCode(int code) {
        for (MessageType type : MessageType.values()) {
            if (type.getCode() == code ) {
                return type;
            }
        }
        throw new IllegalArgumentException("Invalid code :" + code);
    }

    public Integer getCode() {
        return code;
    }
    
}
