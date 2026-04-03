package com.gezicoding.momentservice.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;

import com.gezicoding.momentservice.constants.NoticeMomentEnum;
import com.gezicoding.momentservice.data.createmoment.MomentRTCVO;
import com.gezicoding.momentservice.service.MomentNotificationService;
import com.gezicoding.momentservice.utils.SendHttpRequestUtils;

import lombok.RequiredArgsConstructor;

@Service
@Slf4j
@RequiredArgsConstructor
public class MomentNotificationServiceImpl implements MomentNotificationService {

    @Autowired
    private SendHttpRequestUtils sendHttpRequestUtils;

    /**
     * 发送朋友圈互动通知(包括点赞、评论)
     * @param senderId 发送者ID
     * @param momentId 朋友圈ID
     * @param receiverIds 接收者ID列表
     * @throws Exception
     */
    @Override
    public void sendInteractNotification(Long senderId, Long momentId, List<Long> receiverIds) throws Exception {
        if (receiverIds == null ||receiverIds.isEmpty()) {
            log.info("没有通知接受者");
            return;
        }

        MomentRTCVO momentRTCVO = new MomentRTCVO();
        momentRTCVO.setNoticeType(NoticeMomentEnum.CREATE_MOMENT_COMMENT_LIKE_NOTICE.getValue())
                .setReceiveUserIds(receiverIds);
        // 发送通知
        sendHttpRequestUtils.sendNotification(
            momentRTCVO,
            senderId,
            NoticeMomentEnum.CREATE_MOMENT_COMMENT_LIKE_NOTICE.getValue(),
            momentId
        );
        log.debug("点赞或评论发送通知完成, momentId: {}", momentId);
    }

    /**
     * 发送朋友圈创建通知
     * @param senderId 发送者ID
     * @param avatar 发送者头像
     * @param momentId 朋友圈ID
     * @param receiverIds 接收者ID列表
     */
    @Override
    public void sendMomentCreationNotification(Long senderId, String avatar, Long momentId, List<Long> receiverIds) throws Exception {
        log.debug("Starting Sending Moment Creation Notification From User: {} TO {}", senderId, receiverIds);
        
        MomentRTCVO momentRTCVO = new MomentRTCVO();
        momentRTCVO.setNoticeType(NoticeMomentEnum.CREATE_MOMENT_NOTICE.getValue());
        momentRTCVO.setAvatar(avatar);
        momentRTCVO.setReceiveUserIds(receiverIds);
        momentRTCVO.setTotal(receiverIds.size());

        sendHttpRequestUtils.sendNotification(
                momentRTCVO,
                senderId,
                NoticeMomentEnum.CREATE_MOMENT_NOTICE.getValue(),
                momentId
        );
        log.debug("朋友圈创建通知完成, momentId: {}", momentId);
    }


}
