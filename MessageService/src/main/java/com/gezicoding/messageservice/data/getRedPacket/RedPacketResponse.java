package com.gezicoding.messageservice.data.getRedPacket;

import java.math.BigDecimal;
import java.util.List;

import com.gezicoding.messageservice.data.receiveRedPacket.RedPacketUser;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.experimental.Accessors;

@Data
@AllArgsConstructor
@Accessors(chain = true)
public class RedPacketResponse {

    /**
     * 红包领取用户列表
     */
    private List<RedPacketUser> redPacketUsers;

    /**
     * 发送者名称
     */
    private String senderName;

    /**
     * 发送者头像
     */
    private String senderAvatar;

    /**
     * 红包封面文案
     */
    private String redPacketWrapperText;

    /**
     * 红包类型：1普通红包，2拼手气红包
     */
    private Integer redPacketType;

    /**
     * 红包总金额
     */
    private BigDecimal totalAmount;

    /**
     * 红包总个数
     */
    private Integer totalCount;

    /**
     * 剩余金额
     */
    private BigDecimal remainingAmount;

    /**
     * 剩余个数
     */
    private Integer remainingCount;

    /**
     * 状态：0正常,1未领取完，2已领取完，3已过期
     */
    private Integer status;
}
