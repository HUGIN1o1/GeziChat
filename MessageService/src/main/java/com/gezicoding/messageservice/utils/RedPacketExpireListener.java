package com.gezicoding.messageservice.utils;

import com.gezicoding.messageservice.constant.RedPacketConstants;
import com.gezicoding.messageservice.service.RedPacketService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;

import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class RedPacketExpireListener implements MessageListener {


    @Autowired
    private RedPacketService redPacketService;
    
    @Override
    public void onMessage(@NonNull Message message, @Nullable byte[] pattern) {
        String expiredKey = message.toString();
        log.info("expired redpacket key:{}" , expiredKey);
        if (expiredKey.startsWith(RedPacketConstants.RED_PACKET_KEY_PREFIX.getValue())) {
            String substring = expiredKey.substring(RedPacketConstants.RED_PACKET_KEY_PREFIX.getValue().length());
            long redPacketID = Long.parseLong(substring);

            log.info("Get Expired RedPacket ID: " + redPacketID);

            try{
                redPacketService.handleExpiredRedPacket(redPacketID);
            }catch (Exception e){
                throw new RuntimeException(e);
            }
        }
        
    }
}
