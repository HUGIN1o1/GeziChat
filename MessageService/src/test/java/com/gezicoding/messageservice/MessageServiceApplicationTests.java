package com.gezicoding.messageservice;

import com.gezicoding.messageservice.mapper.FriendMapper;
import com.gezicoding.messageservice.mapper.MessageMapper;
import com.gezicoding.messageservice.model.Friend;
import com.gezicoding.messageservice.model.Message;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import org.springframework.beans.factory.annotation.Autowired;

@SpringBootTest
class MessageingServiceApplicationTests {

    @Autowired
    private MessageMapper messageMapper;

    @Autowired
    private FriendMapper friendMapper;
    

    @Test
    void testFriendMapper() {
        Friend friend = friendMapper.selectFriendship(1L, 2L);
        System.out.println(friend);
    }

}

