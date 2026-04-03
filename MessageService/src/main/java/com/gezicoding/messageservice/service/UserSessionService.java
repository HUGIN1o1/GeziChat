package com.gezicoding.messageservice.service;

import java.util.List;

import com.baomidou.mybatisplus.extension.service.IService;
import com.gezicoding.messageservice.model.UserSession;

/**
 * @author hugin1_1
 * @description 针对表【user_session(用户会话表)】的数据库操作Service
 * @createDate 2026-03-15 17:54:30
 */
public interface UserSessionService extends IService<UserSession> {
    /**
     * 通过sessionId获取群聊内客户
     */
    List<Long> getUsersBySessionId(Long sessionId);

}
