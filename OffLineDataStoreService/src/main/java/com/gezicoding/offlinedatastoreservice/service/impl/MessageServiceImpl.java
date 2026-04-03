package com.gezicoding.offlinedatastoreservice.service.impl;

import com.gezicoding.offlinedatastoreservice.service.MessageService;
import com.gezicoding.offlinedatastoreservice.service.SessionService;
import com.gezicoding.offlinedatastoreservice.service.UserSessionService;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import com.gezicoding.offlinedatastoreservice.common.TextMessage;
import com.gezicoding.offlinedatastoreservice.constants.config.ConfigEnum;
import com.gezicoding.offlinedatastoreservice.data.offlinemessage.OfflineMessage;
import com.gezicoding.offlinedatastoreservice.data.offlinemessage.OfflineMessageBody;
import com.gezicoding.offlinedatastoreservice.data.offlinemessage.OfflineMessageDetail;
import com.gezicoding.offlinedatastoreservice.data.offlinemessage.OfflineMessageRequest;
import com.gezicoding.offlinedatastoreservice.data.offlinemessage.OfflineMessageResponse;
import com.gezicoding.offlinedatastoreservice.data.offlinemessage.OfflineRedPacketMessageBody;
import com.gezicoding.offlinedatastoreservice.mapper.MessageMapper;
import com.gezicoding.offlinedatastoreservice.model.Message;
import com.gezicoding.offlinedatastoreservice.model.RedPacket;
import com.gezicoding.offlinedatastoreservice.model.Session;
import com.gezicoding.offlinedatastoreservice.model.User;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Set;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class MessageServiceImpl extends ServiceImpl<MessageMapper, Message> implements MessageService{

    @Autowired
    private MessageMapper messageMapper;

    @Autowired
    private UserSessionService userSessionService;

    @Autowired
    private SessionService sessionService;

    @Override
    public void saveOfflineMessage(String message) {
        TextMessage textMessage = JSONUtil.toBean(message, TextMessage.class);
        Message msg = new Message();
        BeanUtil.copyProperties(textMessage, msg);

        msg.setContent(textMessage.getBody().getContent());
        msg.setReplyId(textMessage.getBody().getReplyId());
        msg.setSenderId(textMessage.getSendUserId());
        log.info("Save offline message: {}", msg);

        int insert = messageMapper.insert(msg);
        if (insert != 1) {
            throw new RuntimeException("Save offline message failed, message: " + msg);
        }
    }

    /**
     * 获取Session内的消息详情
     * @param sessionId 会话ID集合
     * @param time 时间
     * @return 消息详情集合
     */
    private HashMap<Long, List<OfflineMessageDetail>> getOfflineMessageDetails(Set<Long> sessionId, String time) {
        HashMap<Long, List<OfflineMessageDetail>> messageMap = new HashMap<>();
        LocalDate dateTime = LocalDate.parse(time, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        MPJLambdaWrapper<Message> wrapper = new MPJLambdaWrapper<Message>()
                .selectAll(Message.class)
                .selectAll(RedPacket.class)
                .selectAll(User.class)
                .selectAssociation(RedPacket.class, Message::getRedPacket)
                .selectAssociation(User.class, Message::getUser)
                .leftJoin(RedPacket.class, RedPacket::getRedPacketId, Message::getContent)
                .leftJoin(User.class, User::getUserId, Message::getSenderId)                
                .in("t.session_id", sessionId)
                .ge("t.created_at", dateTime);

        List<Message> messages = messageMapper.selectJoinList(Message.class, wrapper);

        log.info("messages:{}", messages);
        for (Message message : messages) {
            OfflineMessageDetail offlineMsgDetail = new OfflineMessageDetail();
            OfflineMessageBody offlineMessageBody = new OfflineMessageBody();

            SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

            offlineMessageBody.setCreatedAt(formatter.format(message.getCreatedAt()));
            offlineMessageBody.setContent(message.getContent());

            if (message.getReplyId() != null) {
                offlineMessageBody.setReplyId(message.getReplyId().toString());
            }

            offlineMsgDetail.setOfflineMessageBody(offlineMessageBody);

            //如果是红包则设置红包封面文案
            if (message.getType().equals(Integer.valueOf(ConfigEnum.MESSAGE_TYPE.getValue()))) {
                OfflineRedPacketMessageBody body = new OfflineRedPacketMessageBody(message.getRedPacket().getRedPacketWrapperText());
                BeanUtils.copyProperties(offlineMessageBody, body);

                offlineMsgDetail.setOfflineMessageBody(body);
            }

            // 设置发送人信息
            offlineMsgDetail.setUserName(message.getUser().getUserName());
            offlineMsgDetail.setAvatar(message.getUser().getAvatar());

            // 设置消息详情信息
            offlineMsgDetail.setMessageId(message.getMessageId().toString());
            offlineMsgDetail.setSendUserId(message.getSenderId().toString());
            offlineMsgDetail.setType(message.getType());

            // 如果不存在当前 sessionId 则需要初始化
            if (!messageMap.containsKey(message.getSessionId())){
                messageMap.put(message.getSessionId(), new ArrayList<>());
            }

            messageMap.get(message.getSessionId()).add(offlineMsgDetail);
        }

        return messageMap;
    }

    @Override
    public OfflineMessageResponse getOfflineMessage(OfflineMessageRequest request) {
        Set<Long> sessionIds = userSessionService.findSessionIdsByUserId(request.getUserId());
        
        OfflineMessageResponse response = new OfflineMessageResponse();
        List<OfflineMessage> offlineMessages = new ArrayList<>();

        if (sessionIds.isEmpty()) {
            return response;
        }

        HashMap<Long, List<OfflineMessageDetail>> offlineMsgDetails = this.getOfflineMessageDetails(sessionIds, request.getTime());
        List<Session> sessions = sessionService.listByIds(sessionIds);

        for(Session session : sessions) {
            OfflineMessage offlineMessage = new OfflineMessage();
            offlineMessage.setSessionId(session.getId().toString());
            offlineMessage.setSessionType(session.getType());

            if (session.getType().equals(Integer.valueOf(ConfigEnum.GROUP_TYPE.getValue()))) {
                offlineMessage.setSessionAvatar(ConfigEnum.GROUP_AVATAR.getValue());
                offlineMessage.setSessionName(session.getName());
            }

            List<OfflineMessageDetail> offlineMessageList = offlineMsgDetails.get(session.getId());
            if (offlineMessageList!=null){
                offlineMessage.setOfflineMessageDetails(offlineMessageList);
                offlineMessage.setTotal((long) offlineMessageList.size());

                offlineMessages.add(offlineMessage);
            }
        }
        response.setOfflineMessages(offlineMessages);
        return response;
    }

}
