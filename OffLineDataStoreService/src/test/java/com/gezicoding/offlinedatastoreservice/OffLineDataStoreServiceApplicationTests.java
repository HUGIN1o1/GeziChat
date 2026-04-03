package com.gezicoding.offlinedatastoreservice;

import java.util.Set;

import com.gezicoding.offlinedatastoreservice.service.UserSessionService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class OffLineDataStoreServiceApplicationTests {


    @Autowired
    UserSessionService userSessionService;

    @Test
    void contextLoads() {
    }

    @Test
    void testFindSessionIdsByUserId() {
        Set<Long> sessionIds = userSessionService.findSessionIdsByUserId(1L);
        System.out.println(sessionIds);
    }

}
