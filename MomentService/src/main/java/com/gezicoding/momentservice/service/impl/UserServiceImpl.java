package com.gezicoding.momentservice.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gezicoding.momentservice.mapper.UserMapper;
import com.gezicoding.momentservice.model.User;
import com.gezicoding.momentservice.service.UserService;

import org.springframework.stereotype.Service;

@Service
@SuppressWarnings("all")
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

}
