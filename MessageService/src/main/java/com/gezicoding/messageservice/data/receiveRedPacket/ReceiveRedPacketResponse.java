package com.gezicoding.messageservice.data.receiveRedPacket;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.experimental.Accessors;

@Data
@AllArgsConstructor
@Accessors(chain = true)
public class ReceiveRedPacketResponse {

    private BigDecimal receivedAmount;

    /**
     * 状态 0 成功 1 失败
     */
    private Integer status;
}