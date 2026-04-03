package com.gezicoding.messageservice.service.impl;

import com.gezicoding.messageservice.mapper.UserMapper;
import com.gezicoding.messageservice.model.User;
import com.gezicoding.messageservice.service.UserService;

import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

}
