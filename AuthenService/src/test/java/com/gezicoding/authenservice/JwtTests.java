package com.gezicoding.authenservice;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import io.jsonwebtoken.Claims;

import com.gezicoding.authenservice.mapper.UserMapper;
import com.gezicoding.authenservice.utils.JwtUtils;

@SpringBootTest
public class JwtTests {

    @Autowired
    UserMapper userMapper;

    @Test
    public void testJwt() {
        String jwt = JwtUtils.genJwt("1234567890");
        System.out.println(jwt);
        System.out.println("--------------------------------");
        Claims claims = JwtUtils.parse(jwt);
        System.out.println(claims);
        System.out.println("--------------------------------");
        // Assertions.assertEquals("1234567890", claims.getSubject());
    }
    public static void main(String[] args) {
        String jwt = JwtUtils.genJwt("1234567890");
        System.out.println(jwt);
        System.out.println("--------------------------------");
        Claims claims = JwtUtils.parse(jwt);
        System.out.println(claims.getSubject());
        System.out.println("--------------------------------");
    }

    @Test
    public void testMapper(){
        System.out.println(userMapper.selectAllUsers());
    }
}
