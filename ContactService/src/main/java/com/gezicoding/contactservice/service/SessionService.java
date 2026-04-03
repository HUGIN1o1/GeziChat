package com.gezicoding.contactservice.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.gezicoding.contactservice.data.CreateGroup.CreateGroupRequest;
import com.gezicoding.contactservice.data.CreateGroup.CreateGroupResponse;
import com.gezicoding.contactservice.exception.ServiceException;
import com.gezicoding.contactservice.model.Session;

/**
 * 会话（session 表）服务
 */
public interface SessionService extends IService<Session> {

    /**
     * 创建群聊
     * @param request 创建群聊请求
     * @return 创建群聊响应
     */
    CreateGroupResponse createGroup(CreateGroupRequest request) throws ServiceException;
}
