package com.gezicoding.messageservice;

import com.gezicoding.messageservice.mapper.RedPacketMapper;
import com.gezicoding.messageservice.model.RedPacket;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import org.springframework.beans.factory.annotation.Autowired;

@SpringBootTest
class RedPacketTest {

    @Autowired
    private RedPacketMapper redPacketMapper;

    @Test
    void testRedPacketMapper() {
        RedPacket redPackets = redPacketMapper.selectById(1L);
        System.out.println(redPackets);
    }

}
