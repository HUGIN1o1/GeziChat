package com.gezicoding.authenservice;

import com.gezicoding.authenservice.model.User;
import com.gezicoding.authenservice.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class AuthenServiceApplicationTests {

    @Autowired
    private UserService userService;

    @Test
    void testUserService() {
        User u = userService.getById(1L);
        System.out.println(u);
    }

    @Test
    void contextLoads() {
    }

}
