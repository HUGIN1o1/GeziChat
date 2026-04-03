package com.gezicoding.contactservice.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gezicoding.contactservice.mapper.UserSessionMapper;
import com.gezicoding.contactservice.model.UserSession;
import com.gezicoding.contactservice.service.UserSessionService;
import org.springframework.stereotype.Service;

@Service
public class UserSessionServiceImpl extends ServiceImpl<UserSessionMapper, UserSession> implements UserSessionService {
}
