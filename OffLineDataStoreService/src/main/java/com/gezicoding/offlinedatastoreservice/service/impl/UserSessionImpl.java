package com.gezicoding.offlinedatastoreservice.service.impl;

import java.util.Collections;
import java.util.Set;
import java.util.stream.Collectors;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gezicoding.offlinedatastoreservice.mapper.UserSessionMapper;
import com.gezicoding.offlinedatastoreservice.model.UserSession;
import com.gezicoding.offlinedatastoreservice.service.UserSessionService;
import org.springframework.stereotype.Service;

@Service
public class UserSessionImpl extends ServiceImpl<UserSessionMapper, UserSession> implements UserSessionService {

    @Override
    public Set<Long> findSessionIdsByUserId(Long userId) {
        if (userId == null) {
            return Collections.emptySet();
        }
        return lambdaQuery()
                .eq(UserSession::getUserId, userId)
                .list()
                .stream()
                .map(UserSession::getSessionId)
                .filter(sessionId -> sessionId != null)
                .collect(Collectors.toSet());
    }
}
