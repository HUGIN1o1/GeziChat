package com.gezicoding.messageservice.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.gezicoding.messageservice.data.sendRedPackage.SendRedPacketRequest;
import com.gezicoding.messageservice.data.sendRedPackage.SendRedPacketResponse;
import com.gezicoding.messageservice.exception.ServiceException;
import com.gezicoding.messageservice.model.RedPacket;

/**
 * 红包主表业务接口。
 */
public interface RedPacketService extends IService<RedPacket> {

    /**
     * 发送红包
     * @param request
     * @return
     * @throws Exception
     */
    SendRedPacketResponse sendRedPacket(SendRedPacketRequest request) throws ServiceException;


    /**
     * 红包过期处理
     *
     * @param redPacketId 红包Id
     */
    void handleExpiredRedPacket(Long redPacketId);
}

