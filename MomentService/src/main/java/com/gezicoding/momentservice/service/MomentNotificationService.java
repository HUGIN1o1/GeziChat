package com.gezicoding.momentservice.service;

import java.util.List;

/**
 * 朋友圈通知服务
 */
public interface MomentNotificationService {

    /**
     * 发送朋友圈创建通知
     * @param senderId 发送者ID
     * @param avatar 发送者头像
     * @param momentId 朋友圈ID
     * @param receiverIds 接收者ID列表
     */
    void sendMomentCreationNotification(Long senderId, String avatar, Long momentId, List<Long> receiverIds) throws Exception;


    /**
     * 发送朋友圈互动通知(包括点赞、评论)
     * @param senderId 发送者ID
     * @param momentId 朋友圈ID
     * @param receiverIds 接收者ID列
     * @throws Exception
     */
    void sendInteractNotification(Long senderId, Long momentId, List<Long> receiverIds) throws Exception;
}
