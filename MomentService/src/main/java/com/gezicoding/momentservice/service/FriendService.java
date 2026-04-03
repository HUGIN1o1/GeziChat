package com.gezicoding.momentservice.service;

import java.util.List;

import com.baomidou.mybatisplus.extension.service.IService;
import com.gezicoding.momentservice.model.Friend;

/**
 * 好友关系服务
 */
public interface FriendService extends IService<Friend> {

    /**
     * 查询某用户的好友 userId 列表
     * @param userId
     * @return
     */
    List<Long> getFriendIdsByUserId(Long userId);
}
