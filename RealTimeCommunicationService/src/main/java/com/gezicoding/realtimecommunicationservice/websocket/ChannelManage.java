package com.gezicoding.realtimecommunicationservice.websocket;

import io.netty.channel.Channel;

import java.util.concurrent.ConcurrentHashMap;

/**
 * @description: 管道管理
 * @author：hugin1_1 邮箱：hugin1_1@sina.com
 * @date: 2026/3/11
 */
public class ChannelManage {
    public static final ConcurrentHashMap<String, Channel> USER_CHANNEL_MAP = new ConcurrentHashMap<>();
    public static final ConcurrentHashMap<Channel, String> CHANNEL_USER_MAP = new ConcurrentHashMap<>();

    public static void addUserChannel(String userId, Channel channel) {
        USER_CHANNEL_MAP.put(userId, channel);
    }
    public static void removeChannel(String userId) {
        USER_CHANNEL_MAP.remove(userId);
    }

    public static Channel getChannelByUserID(String userId) {
        return USER_CHANNEL_MAP.get(userId);
    }

    public static void addChannelUser(String userId, Channel channel) {
        CHANNEL_USER_MAP.put(channel, userId);
    }

    public static void removeUserId(Channel channel) {
        CHANNEL_USER_MAP.remove(channel);
    }

    public static String getUserIdByChannel(Channel channel) {
        return CHANNEL_USER_MAP.get(channel);
    }

}
