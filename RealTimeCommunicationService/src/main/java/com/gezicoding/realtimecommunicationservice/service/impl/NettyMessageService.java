package com.gezicoding.realtimecommunicationservice.service.impl;


import java.util.List;

import com.gezicoding.realtimecommunicationservice.constant.MessageType;
import com.gezicoding.realtimecommunicationservice.constant.PushTypeEnum;
import com.gezicoding.realtimecommunicationservice.exception.ServiceException;
import com.gezicoding.realtimecommunicationservice.model.dto.MessageDTO;
import com.gezicoding.realtimecommunicationservice.model.message.PictureMessage;
import com.gezicoding.realtimecommunicationservice.model.message.PictureMessageBody;
import com.gezicoding.realtimecommunicationservice.model.message.TextMessage;
import com.gezicoding.realtimecommunicationservice.model.message.TextMessageBody;
import com.gezicoding.realtimecommunicationservice.model.pushmoment.FriendApplicationNotification;
import com.gezicoding.realtimecommunicationservice.model.pushmoment.NewGroupSessionNotification;
import com.gezicoding.realtimecommunicationservice.model.pushmoment.NewSessionNotification;
import com.gezicoding.realtimecommunicationservice.model.pushmoment.PushMomentRequest;
import com.gezicoding.realtimecommunicationservice.model.receive.ReceiveMessageRequest;
import com.gezicoding.realtimecommunicationservice.websocket.ChannelManage;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import io.netty.channel.ChannelFutureListener;

@Slf4j
@Service
@RequiredArgsConstructor
public class NettyMessageService {
    public void sendMessageToUser(ReceiveMessageRequest request) {
        // ConcurrentHashMap<String, Channel> map = ChannelManage.getUserChannelMap();
        switch (MessageType.fromCode(request.getType())) {
            case TEXT_MESSGE:
                TextMessage textMessage = new TextMessage();
                BeanUtils.copyProperties(request, textMessage);
                TextMessageBody textMessageBody = BeanUtil.toBean(request.getBody(), TextMessageBody.class);
                textMessage.setBody(textMessageBody);
                log.info("Sending Text Message: {}", textMessage);
                List<Long> textReceiveUerIds = textMessage.getReceiveUserIds();
                textMessage.setReceiveUserIds(null);
                for(Long uuid : textReceiveUerIds) {
                    Channel channel = ChannelManage.getChannelByUserID(uuid.toString());
                    log.info("uuid: {}, exists channel {}", uuid,  channel != null);
                    if (channel != null) {
                        log.info("Call SendPush: {}", uuid);
                        sendPushMessage(PushTypeEnum.MESSAGE_NOTIFICATION, textMessage, uuid.toString());
                    }
                }
                break;
            case PICTURE_MESSAGE:
                PictureMessage pictureMessage = new PictureMessage();
                BeanUtils.copyProperties(request, pictureMessage);
                PictureMessageBody pictureMessageBody = BeanUtil.toBean(request.getBody(), PictureMessageBody.class);
                pictureMessage.setBody(pictureMessageBody);
                log.info("Sending Picture Message: {}", pictureMessage);
                for(Long uuid : pictureMessage.getReceiveUserIds()) {
                    if (ChannelManage.getChannelByUserID(uuid.toString()) != null) {
                        sendPushMessage(PushTypeEnum.MESSAGE_NOTIFICATION, pictureMessage, uuid.toString());
                    }
                }
                break;
        }
    }

    /**
     * 发送朋友圈通知
     * @param request 朋友圈通知请求
     * @return void
     * @throws ServiceException 如果请求参数为空或用户不存在
     */
    public void sendNoticeMoment(PushMomentRequest request) {
        List<Long> receiveUserIds = request.getReceiveUserIds();
        for(Long uuid : receiveUserIds) {
            if (ChannelManage.getChannelByUserID(uuid.toString()) != null) {
                sendPushMessage(PushTypeEnum.MOMENT_NOTIFICATION, request, uuid.toString());
            }
        }
    }


    /**
     * 发送不同类型消息到对应
     * @param pushType
     * @param data
     * @param receiveUsrId
     */
    public void sendPushMessage(PushTypeEnum pushType, Object data, String receiveUsrId) {
        if (pushType == null || data == null || receiveUsrId == null) {
            log.error("pushType or data or receiveUsrId is null");
            throw new ServiceException("pushType or data or receiveUsrId is null");
        }
        MessageDTO messageDTO = new MessageDTO();
        messageDTO.setMessageType(pushType.getCode());
        messageDTO.setData(data);
        Channel channel = ChannelManage.getChannelByUserID(receiveUsrId);
        if (channel != null && channel.isActive()) {
            log.info("Sending push message to user. Channel active: {}, Channel ID: {}, Data: {}",
                channel.isActive(),
                channel.id(),
                JSONUtil.toJsonStr(messageDTO)
            );
            TextWebSocketFrame frame = new TextWebSocketFrame(JSONUtil.toJsonStr(messageDTO));
            // 异步发送消息, 使用addListener监听发送结果
            channel.writeAndFlush(frame).addListener(new ChannelFutureListener() {
                @Override
                public void operationComplete(ChannelFuture future) throws Exception {
                    if (future.isSuccess()) {
                        log.info("消息发送成功: {}", messageDTO);
                    } else {
                        log.error("消息发送失败: {}", future.cause());
                    }
                }
            });
        }
    }

    public void sendFriendApplicationNotification(FriendApplicationNotification notification, String userId) {
        sendPushMessage(PushTypeEnum.FRIEND_APPLICATION_NOTIFICATION, notification, userId);
    }

    /**
     * 发送新会话通知
     * @param notification 新会话通知对象   
     * @param userId 接收者ID
     * @return void
     */
    public void sendNewSessionNotification(NewSessionNotification notification, String userId) {
        sendPushMessage(PushTypeEnum.NEW_SESSION_NOTIFICATION, notification, userId);
    }


    /**
     * 发送新群会话通知
     * @param notification 新群会话通知对象
     * @param userId 接收者ID
     * @return void
     */
    public void sendNewGroupSessionNotification(NewGroupSessionNotification notification, String userId) {
        sendPushMessage(PushTypeEnum.NEW_SESSION_NOTIFICATION, notification, userId);
    }
}
