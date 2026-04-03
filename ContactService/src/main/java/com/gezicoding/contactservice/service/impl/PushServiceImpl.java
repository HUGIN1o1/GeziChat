package com.gezicoding.contactservice.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson.JSON;
import com.gezicoding.contactservice.constant.ConfigEnum;
import com.gezicoding.contactservice.constant.UrlEnum;
import com.gezicoding.contactservice.data.addfriend.FriendApplicationNotification;
import com.gezicoding.contactservice.data.pushNotification.NewGroupSessionNotification;
import com.gezicoding.contactservice.data.pushNotification.NewSessionNotification;
import com.gezicoding.contactservice.service.PushService;

import lombok.extern.slf4j.Slf4j;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

@Service
@Slf4j
public class PushServiceImpl implements PushService{

    private final OkHttpClient okHttpClient;

    private final RedisTemplate<String, String> redisTemplate;  

    @Autowired
    public PushServiceImpl(RedisTemplate<String, String> redisTemplate) {
        this.okHttpClient = new OkHttpClient();
        this.redisTemplate = redisTemplate;
    }


    @Override
    public void pushNewApply(Long userId, FriendApplicationNotification notification) throws Exception {
        log.info("推送好友申请通知，接收者ID：{}，通知对象：{}", userId, notification);
        String urlEndpoint = UrlEnum.PUSH_NEW_APPLY.getUrl();
        pushNotification(userId, notification, urlEndpoint, "用户已下线，推送好友申请消息失败");
    }

    private void pushNotification(Long userId, Object notification, String urlEndPoint, String offlineMsg) throws Exception {
        String nettyServerIP = redisTemplate.opsForValue().get("user:session:" + userId.toString());

        if (nettyServerIP != null) {        
            String json = JSON.toJSONString(notification);
            MediaType mediaType = MediaType.get(ConfigEnum.MEDIA_TYPE.getValue());
            RequestBody requestBody = RequestBody.create(mediaType, json);

            Request request = new Request.Builder()
            .url("http://" + nettyServerIP + ":8086" + urlEndPoint + userId)
            .post(requestBody)
            .build();

            try (Response response = okHttpClient.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    log.error("推送消息失败，用户ID: {}, 响应码: {}, 响应消息: {}", userId, response.code(), response.message());
                    // 根据需求，可以选择是否抛出异常或执行其他逻辑
                } else {
                    log.info("成功推送消息给用户ID: {}", userId);
                }
            }

        } else {
            log.info(offlineMsg);
        }
    }


    @Override
    public void pushGroupNewSession(Long userId, NewGroupSessionNotification notification) throws Exception {
        String urlEndpoint = UrlEnum.PUSH_NEW_GROUP_SESSION.getUrl();
        pushNotification(userId, notification, urlEndpoint, "用户已下线，推送创建群新会话消息失败");
    }


    @Override
    public void pushNewSession(Long userId, NewSessionNotification notification) throws Exception {
        String urlEndpoint = UrlEnum.PUSH_NEW_SESSION.getUrl();
        pushNotification(userId, notification, urlEndpoint, "用户已下线，推送创建新会话消息失败");
    }

}
