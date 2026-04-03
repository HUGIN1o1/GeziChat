package com.gezicoding.offlinedatastoreservice.service;

import java.util.Set;

import com.baomidou.mybatisplus.extension.service.IService;
import com.gezicoding.offlinedatastoreservice.model.UserSession;

/**
 * @author GeziCoding
 * @description 用户会话服务
 * @see UserSession
 */
public interface UserSessionService extends IService<UserSession> {

    /**
     * 根据用户ID查询会话ID集合
     * @param userId 用户ID
     * @return 会话ID集合
     */
    Set<Long> findSessionIdsByUserId(Long userId);
}
