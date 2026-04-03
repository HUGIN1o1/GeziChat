package com.gezicoding.messageservice.service.impl;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gezicoding.messageservice.mapper.UserSessionMapper;
import com.gezicoding.messageservice.model.UserSession;
import com.gezicoding.messageservice.service.UserSessionService;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class UserSessionServiceImpl extends ServiceImpl<UserSessionMapper, UserSession> implements UserSessionService {

    /**
     * 通过sessionId获取群聊内客户
     * @param sessionId
     * @return 群聊内客户ID列表
     */
    @Override
    public List<Long> getUsersBySessionId(Long sessionId) {
        List<UserSession> list = this.list(new QueryWrapper<UserSession>().eq("session_id", sessionId));
        return list.stream().map(UserSession::getUserId).collect(Collectors.toList());
    }
}
