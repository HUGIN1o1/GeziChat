package com.gezicoding.realtimecommunicationservice.utils;

import io.netty.channel.Channel;
import io.netty.channel.ChannelHandler.Sharable;
import io.netty.handler.codec.http.websocketx.WebSocketServerHandshaker;
import io.netty.util.AttributeKey;
import io.netty.util.Attribute;

/**
 * @description:
 * @author：戈梓闻 邮箱：hugin1_1@sina.com
 * @date: 2026/3/11
 */
@Sharable
public class NettyUtils {

    public static AttributeKey<String> TOKEN = AttributeKey.valueOf("token");
    public static AttributeKey<String> UID = AttributeKey.valueOf("userUuid");
    public static AttributeKey<WebSocketServerHandshaker> HAND_SHAKER_ATTR = 
                                AttributeKey.valueOf(WebSocketServerHandshaker.class, "HANDSHAKE");
    public static<T> void setAttr(Channel channel, AttributeKey<T> attrKey, T data) {
        Attribute<T> attr = channel.attr(attrKey);
        attr.set(data);
    }

    public static<T> T getAttr(Channel channel, AttributeKey<T> attributeKey) {
        return channel.attr(attributeKey).get();
    }
}
