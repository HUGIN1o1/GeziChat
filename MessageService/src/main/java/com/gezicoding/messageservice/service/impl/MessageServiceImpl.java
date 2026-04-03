package com.gezicoding.messageservice.service.impl;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.TimeZone;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gezicoding.messageservice.constant.ConfigEnum;
import com.gezicoding.messageservice.constant.SessionType;
import com.gezicoding.messageservice.constant.UserConstants;
import com.gezicoding.messageservice.data.sendMsg.AppMessage;
import com.gezicoding.messageservice.data.sendMsg.KafkaMsgVO;
import com.gezicoding.messageservice.data.sendMsg.SendMsgRequest;
import com.gezicoding.messageservice.data.sendMsg.SendMsgResponse;
import com.gezicoding.messageservice.exception.ServiceException;
import com.gezicoding.messageservice.mapper.FriendMapper;
import com.gezicoding.messageservice.mapper.MessageMapper;
import com.gezicoding.messageservice.model.Friend;
import com.gezicoding.messageservice.model.Message;
import com.gezicoding.messageservice.model.Session;
import com.gezicoding.messageservice.model.User;
import com.gezicoding.messageservice.service.MessageService;
import com.gezicoding.messageservice.service.SessionService;
import com.gezicoding.messageservice.service.UserService;
import com.gezicoding.messageservice.service.UserSessionService;

import org.springframework.beans.BeanUtils;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;


import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.IdUtil;
import lombok.extern.slf4j.Slf4j;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;

@Service
@Slf4j
public class MessageServiceImpl extends ServiceImpl<MessageMapper, Message> implements MessageService{
    private static final int STATUS_ACTIVE = 1;
    private static final String TIME_ZONE_SHANGHAI = "Asia/Shanghai";
    private static final String DEFAULT_AVATAR = "https://img.remit.ee/api/file/BQACAgUAAyEGAASHRsPbAAEQoltpf3e7-JEnZm2tAAEeAVyi8aQV8TQAAhQfAAIg-vlXgzCfHrxynlU4BA.png";
    private static final String REAL_TIME_COMMUNICATION_SERVICE = "RealTimeCommunicationService";
    private static final int CORE_POOL_SIZE = 5;
    private static final int MAX_POOL_SIZE = 10;
    private static final int KEEP_ALIVE_TIME = 60;

    private final KafkaTemplate<String, String> kafkaTemplate;

    private final FriendMapper friendMapper;

    private final UserService userService;

    private final UserSessionService userSessionService;

    private final SessionService sessionService;

    private final RedisTemplate<String, String> redisTemplate;

    private final DiscoveryClient discoveryClient;

    private final ThreadPoolExecutor groupMessageExecutor;

    private final OkHttpClient httpClient = new OkHttpClient();

    public MessageServiceImpl(FriendMapper friendMapper, 
                            UserService userService, 
                            UserSessionService userSessionService, 
                            SessionService sessionService, 
                            DiscoveryClient discoveryClient, 
                            RedisTemplate<String, String> redisTemplate,
                            KafkaTemplate<String, String> kafkaTemplate) {
        this.friendMapper = friendMapper;
        this.userService = userService;
        this.userSessionService = userSessionService;
        this.sessionService = sessionService;
        this.discoveryClient = discoveryClient;
        this.redisTemplate = redisTemplate;
        this.kafkaTemplate = kafkaTemplate;
        // 创建群聊消息线程池
        this.groupMessageExecutor = new ThreadPoolExecutor(
            CORE_POOL_SIZE, 
            MAX_POOL_SIZE, 
            KEEP_ALIVE_TIME, 
            TimeUnit.SECONDS, 
            new LinkedBlockingQueue<Runnable>());
    }

    @Override
    public SendMsgResponse sendMessage(SendMsgRequest request) {
        // 1. 校验请求参数, 用户是否真实存在
        validateSender(request.getSendUserId());
        // 2. 判断聊天类型，群聊获取用户名单，校验好友关系
        List<Long> receiverIds = getReceiverIds(request);
            validateReceiver(receiverIds);
        // 3. 构建消息
        AppMessage message = buildMessage(request, receiverIds);
        Long messageId = generateMessageId();
        Date createdAt = new Date();
        message.setMessageId(messageId);
        message.setCreatedAt(formatDate(createdAt));
        // TODO: Kafka消息持久化
        sendKafkaMessage(request, request.getSendUserId(), messageId, createdAt);
        // TODO: 用Netty去发消息
        sendRealtimeMessage(request, message, createdAt);
        
        return buildResponseMsgVo(message);
    }

    /**
     * 发送Kafka消息
     * @param sendMsgRequest
     * @param sendUserId
     * @param messageId
     * @param createdAt
     */
    private void sendKafkaMessage(SendMsgRequest sendMsgRequest, Long sendUserId, Long messageId, Date createdAt) {
        KafkaMsgVO kafkaMsgVO = new KafkaMsgVO();
        BeanUtils.copyProperties(sendMsgRequest, kafkaMsgVO);
        kafkaMsgVO.setMessageId(messageId);
        kafkaMsgVO.setCreateAt(createdAt);

        String kafkaJSON = JSON.toJSONString(kafkaMsgVO);

        kafkaTemplate.send(ConfigEnum.KAFKA_TOPICS.getValue(), sendMsgRequest.getSessionId().toString(), kafkaJSON)
                .addCallback(result -> log.info("Kafka消息发送成功: {}", result.getRecordMetadata()),
                        ex -> log.error("Kafka消息发送失败: {}", ex.getMessage()));
    }


    /**
     * 发送实时消息，包含单聊和群聊，构建消息体并获取接受者NettyServer的IP地址，然后发送消息
     * @param request
     * @param message
     * @param createdAt
     */
    private void sendRealtimeMessage(SendMsgRequest request, AppMessage message, Date createdAt) {
        String json = JSON.toJSONString(message);
        // 获取到了发送者的RealTimeCommunicationService的地址
        String nettyServerIP = redisTemplate.opsForValue().get(UserConstants.USER_SESSION + request.getReceiveUserId().toString());

        RequestBody requestBody = RequestBody.create(
                                MediaType.parse(ConfigEnum.MEDIA_TYPE.getValue()), 
                                json);
        List<ServiceInstance> serviceInstances = discoveryClient.getInstances(REAL_TIME_COMMUNICATION_SERVICE);
        if (serviceInstances == null || serviceInstances.isEmpty()) {
            throw new ServiceException("RealTimeCommunicationService not available");
        }
        if (request.getType() == SessionType.SINGLE.getValue()) {
            sendSingleMessage(request, requestBody, nettyServerIP);
        } else if (request.getType() == SessionType.GROUP.getValue()) {
            sendGroupMessage(serviceInstances, requestBody, nettyServerIP);
        }
    }

    /**
     * 发送群聊消息
     * @param instances
     * @param requestBody
     * @param token
     */
    private void sendGroupMessage(List<ServiceInstance> instances, RequestBody requestBody, String token) {
        for (ServiceInstance instance : instances) {
            groupMessageExecutor.submit(() -> {
                String url = instance.getUri().toString();
                Request request = new Request.Builder()
                        .url(url + ConfigEnum.MSG_URL.getValue())
                        .post(requestBody)
                        .addHeader("Authorization", token)
                        .build();
                try {
                    executeHttpRequest(request);
                    log.info("Successfully sent group message to {}", url);
                } catch (Exception e) {
                    log.error("Failed to send group message {} failure: {}", url, e.getMessage());
                    // 根据需求，可以在此处添加重试机制或其他错误处理逻辑
                }
            });
        }
    }
    
    /**
     * 发送单聊消息
     * @param request
     * @param requestBody
     * @param nettyServerIP
     */
    private void sendSingleMessage(SendMsgRequest request, RequestBody requestBody, String nettyServerIP) {
        String receiveUserId = request.getReceiveUserId().toString();
        try{
            if (nettyServerIP != null) {
                Request httpRequest = new Request.Builder()
                    .url("http://" + nettyServerIP + ":8086" + ConfigEnum.MSG_URL.getValue())
                    .post(requestBody)
                    .build();
                executeHttpRequest(httpRequest);
            } else {
                log.info("Receiver offline {}", receiveUserId);
            }
        } catch(Exception e) {
            log.error("Send single message error: {}", e.getMessage());
            throw new ServiceException("Send single message failed");
        }
    }

    /**
     * 构建发送消息响应体构建
     * @param appMessage
     * @return SendMsgResponse
     */
    private SendMsgResponse buildResponseMsgVo(AppMessage appMessage) {
        SendMsgResponse responseMsgVo = new SendMsgResponse();
        BeanUtils.copyProperties(appMessage, responseMsgVo);
        responseMsgVo.setSessionId(String.valueOf(appMessage.getSessionId()));
        responseMsgVo.setCreatedAt(appMessage.getCreatedAt());
        return responseMsgVo;
    }


    /**
     * 执行HTTP请求
     * @param request
     * @throws IOException
     */
    private void executeHttpRequest(Request request) throws IOException {
        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("HTTP requeset failed: " + response);
            }
            ResponseBody responseBody = response.body();
            if (responseBody != null) {
                String responseString = responseBody.string();
                // 处理响应内容（根据业务需求）
                log.info("HTTP response: {}", responseString);
            }
        }
    }

    /** 
     * 根据request，构建AppMessage
     * @param request
     * @return
     */
    private AppMessage buildMessage(SendMsgRequest request, List<Long> receiverIds) {
        AppMessage message = new AppMessage();
        BeanUtils.copyProperties(request, message);
        message.setBody(request.getBody());
        message.setReceiveUserIds(receiverIds);

        User senderUser = userService.getById(request.getSendUserId());
        message.setAvatar(senderUser.getAvatar());
        message.setUserName(senderUser.getUserName());
        
        Session session = sessionService.getById(request.getSessionId());

        if (session.getType() == SessionType.SINGLE.getValue()) {
            message.setSessionAvatar(null);
            message.setSessionName(null);
        } else {
            message.setSessionAvatar(DEFAULT_AVATAR);
            message.setSessionName(session.getName());
        }
        log.info("AppMessage: {}", message);
        return message;
    }

    /**
     * 用雪花算法生成消息ID
     * @return
     */
    private Long generateMessageId() {
        Snowflake snowflake = IdUtil.getSnowflake(
            Integer.parseInt(ConfigEnum.WORKED_ID.getValue()),
            Integer.parseInt(ConfigEnum.DATACENTER_ID.getValue()));

        return snowflake.nextId();
    }


    private void validateReceiver(List<Long> receiverIds) {
        if (receiverIds == null || receiverIds.isEmpty()) {
            throw new ServiceException("ReceiverIds is empty");
        }
    }

    private void validateSender(Long sendUserId) {
        User user = userService.getById(sendUserId);
        log.info("Sender Status: {}", sendUserId);
        if (user == null || user.getStatus() != STATUS_ACTIVE) {
            throw new ServiceException("Sender " + sendUserId + " Wrong Status");
        }
    }

    

    private List<Long> getReceiverIds(SendMsgRequest request) {
        List<Long> receiverIds = new ArrayList<>();
        int sessionType = request.getSessionType();
        if (sessionType == SessionType.SINGLE.getValue()) {
            receiverIds.add(request.getReceiveUserId());
            validateSingleSession(request.getSendUserId(), request.getReceiveUserId()); // session是否存在
        } else if (sessionType == SessionType.GROUP.getValue()) {
            receiverIds.addAll(userSessionService.getUsersBySessionId(request.getSessionId()));
            boolean removed = receiverIds.remove(request.getSendUserId());
            if (!removed) {
                log.info("SenderID: {} not in group", request.getSendUserId());
            } else {
                throw new ServiceException("SenderID: " + request.getSendUserId() + " not in group");
            }
        }
        return receiverIds;
    }

    /**
     * 校验单聊会话是否存在, 用户是否存在
     * @param sessionId
     * @param receiveUserId
     */
    private void validateSingleSession(Long sendUserId, Long receiveUserId) {
        // 获取User信息，判断用户是否存在，是否被封禁
        User user = userService.getById(receiveUserId);
        if (user == null || user.getStatus() != STATUS_ACTIVE) {
            throw new ServiceException("接收者 " + receiveUserId + " 状态异常");
        }
        Friend friend = friendMapper.selectFriendship(sendUserId, receiveUserId);
        log.info("SenderID: {}, ReceiverID: {}", sendUserId, receiveUserId);
        if (friend == null || friend.getStatus() != STATUS_ACTIVE) {
            throw new ServiceException("发送者 " + sendUserId + " 与接收者 " + receiveUserId + " 不是好友关系");
        }
    }

    private String formatDate(Date date) {
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        formatter.setTimeZone(TimeZone.getTimeZone(TIME_ZONE_SHANGHAI));
        return formatter.format(date);
    }

}
