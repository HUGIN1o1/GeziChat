package com.gezicoding.offlinedatastoreservice.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gezicoding.offlinedatastoreservice.mapper.UserMapper;
import com.gezicoding.offlinedatastoreservice.model.User;
import com.gezicoding.offlinedatastoreservice.service.UserService;
import org.springframework.stereotype.Service;

@Service
@SuppressWarnings({"all"})
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
}
