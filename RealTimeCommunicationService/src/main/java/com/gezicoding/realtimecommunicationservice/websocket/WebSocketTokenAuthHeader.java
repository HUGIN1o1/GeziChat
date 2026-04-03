package com.gezicoding.realtimecommunicationservice.websocket;


import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.handler.codec.http.FullHttpMessage;
import io.netty.handler.codec.http.FullHttpRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import io.netty.channel.ChannelHandler.Sharable;
import java.util.Optional;

import com.gezicoding.realtimecommunicationservice.utils.NettyUtils;


@Slf4j
@Sharable
@RequiredArgsConstructor
public class WebSocketTokenAuthHeader extends ChannelInboundHandlerAdapter  {

    /**
     * 从Http Request管道中读取UserId和token
     */
    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        if (msg instanceof FullHttpRequest) {
            FullHttpMessage request = (FullHttpMessage) msg;
            String userId = Optional.ofNullable(request.headers().get("uerUuid"))
                                    .map(CharSequence::toString).orElse("");
            String token = Optional.ofNullable(request.headers().get("token"))
                                    .map(CharSequence::toString).orElse("");

            NettyUtils.setAttr(ctx.channel(), NettyUtils.UID, userId);
            NettyUtils.setAttr(ctx.channel(), NettyUtils.TOKEN, token);

            ctx.pipeline().remove(this);
            ctx.fireChannelRead(request);
        } else {
            // 将消息传输给下一个
            ctx.fireChannelRead(msg);
        }
    }

}
