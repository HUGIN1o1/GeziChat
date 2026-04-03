package com.gezicoding.messageservice.constant;


/**
 * 红包状态枚举类 1、未领取；2、已领取完；3、已过期
 */
public enum RedPacketStatus {
    UNCLAIMED(1, "未领取"),
    CLAIMED(2, "已领取完"),
    EXPIRED(3, "已过期");

    private final int status;
    private final String description;

    RedPacketStatus(int status, String description) {
        this.status = status;
        this.description = description;
    }

    public int getStatus() {
        return status;
    }

    public String getDescription() {
        return description;
    }

    public static RedPacketStatus fromStatus(int status) {
        for (RedPacketStatus rs : RedPacketStatus.values()) {
            if (rs.getStatus() == status) {
                return rs;
            }
        }
        throw new IllegalArgumentException("未知的红包状态: " + status);
    }
}
