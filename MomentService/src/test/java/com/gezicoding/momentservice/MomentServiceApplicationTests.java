package com.gezicoding.momentservice;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.gezicoding.momentservice.service.FriendService;

@SpringBootTest
class MomentServiceApplicationTests {

    @Autowired
    private FriendService friendService;

    @Test
    void contextLoads() {
        System.out.println(friendService.getFriendIdsByUserId(1L));
    }

}
