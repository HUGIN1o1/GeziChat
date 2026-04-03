package com.gezicoding.contactservice.mapper;

import com.gezicoding.contactservice.model.User;
import com.gezicoding.contactservice.model.UserSession;
import com.gezicoding.contactservice.service.UserService;
import com.gezicoding.contactservice.service.impl.UserServiceImpl;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;
import java.util.List;

@SpringBootTest
class UserSessionMapperTest {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserService userService;

    @Test
    public void testMapper(){
        User user = userService.getById(2039629199425277952L);
    }

}
