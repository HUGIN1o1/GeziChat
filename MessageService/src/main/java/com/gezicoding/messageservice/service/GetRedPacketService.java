package com.gezicoding.messageservice.service;

import java.util.ArrayList;
import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gezicoding.messageservice.data.getRedPacket.RedPacketResponse;
import com.gezicoding.messageservice.data.receiveRedPacket.RedPacketUser;
import com.gezicoding.messageservice.exception.ServiceException;
import com.gezicoding.messageservice.mapper.RedPacketMapper;
import com.gezicoding.messageservice.mapper.RedPacketReceiveMapper;
import com.gezicoding.messageservice.mapper.UserMapper;
import com.gezicoding.messageservice.model.RedPacket;
import com.gezicoding.messageservice.model.RedPacketReceive;
import com.gezicoding.messageservice.model.User;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author hugin1_1
 * @email hugin1_1@sina.com
 * @description 获取红包详情服务
 * @see GetRedPacketService
 * @see RedPacketResponse
 * @see RedPacket
 */
@Service
public class GetRedPacketService extends ServiceImpl<RedPacketMapper, RedPacket> {

    @Autowired
    private RedPacketReceiveMapper redPacketReceiveMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserService userService;

    public RedPacketResponse getRedPacketDetails(Long redPacketId, Integer pageNum, Integer pageSize) throws ServiceException {
        RedPacket redPacket = this.getById(redPacketId);
        if (redPacket == null) {
            throw new ServiceException("红包不存在");
        }


        List<RedPacketReceive> receives = redPacketReceiveMapper.selectByRedPacketId(redPacketId, (pageNum - 1) * pageSize, pageSize);
        List<RedPacketUser> userList = convertReceiverToUser(receives);

        User sender = userService.getById(redPacket.getSenderId());

        return new RedPacketResponse(userList, sender.getUserName(), sender.getAvatar(), redPacket.getRedPacketWrapperText(),
                redPacket.getRedPacketType(), redPacket.getTotalAmount(),redPacket.getTotalCount(),redPacket.getRemainingAmount(),redPacket.getRemainingCount(),redPacket.getStatus());
    }

    private List<RedPacketUser> convertReceiverToUser(List<RedPacketReceive> redPacketReceives) {
        List<RedPacketUser> redPacketUsers = new ArrayList<>();
        for (RedPacketReceive redPacketReceive : redPacketReceives) {
            User user  = userMapper.selectById(redPacketReceive.getReceiverId());   
            redPacketUsers.add(new RedPacketUser(user.getUserName(), user.getAvatar(), String.valueOf(redPacketReceive.getReceivedAt()), redPacketReceive.getAmount()));
        }
        return redPacketUsers;
    }
}
