package com.gezicoding.realtimecommunicationservice.websocket;

import cn.hutool.json.JSONUtil;

import java.net.InetAddress;
import java.util.jar.JarException;

import com.alibaba.nacos.shaded.io.grpc.netty.shaded.io.netty.channel.ChannelHandler.Sharable;
import com.gezicoding.realtimecommunicationservice.constant.MessageTypeEnum;
import com.gezicoding.realtimecommunicationservice.constant.UserConstants;
import com.gezicoding.realtimecommunicationservice.exception.MessageTypeException;
import com.gezicoding.realtimecommunicationservice.model.dto.AckData;
import com.gezicoding.realtimecommunicationservice.model.dto.LogoutData;
import com.gezicoding.realtimecommunicationservice.model.dto.MessageDTO;
import com.gezicoding.realtimecommunicationservice.utils.JwtUtils;
import com.gezicoding.realtimecommunicationservice.utils.NettyUtils;

import org.springframework.data.redis.core.StringRedisTemplate;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import io.netty.handler.codec.http.websocketx.WebSocketServerProtocolHandler;
import io.netty.handler.timeout.IdleStateEvent;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * WebSocket 文本消息入站处理器。
 * 职责包括：
 *  接收并解析客户端发送的 {@link TextWebSocketFrame} 文本消息；
 *  根据 {@link MessageTypeEnum} 对消息进行分类处理（ACK、登出、心跳等）；
 *  处理连接生命周期事件（建立、关闭、异常）；
 *  处理 {@link IdleStateEvent} 空闲事件，实现超时下线；
 *  在 WebSocket 握手成功后，基于 JWT 完成用户认证和 Channel 绑定。
 *  该处理器被标记为 {@link Sharable}，可以在多个 Channel 之间复用。
 *
 * @author hugin1_1
 */
@Slf4j
@Sharable
@AllArgsConstructor
public class MessageInboundHandler extends SimpleChannelInboundHandler<TextWebSocketFrame> {

    private StringRedisTemplate redisTemplate;
    
    /**
     * 处理客户端发送的文本 WebSocket 消息。
     * 
     * 将消息体反序列化为 {@link MessageDTO}，并根据消息类型分发到不同的业务处理方法。
     *
     * @param ctx 当前通道上下文
     * @param msg 文本 WebSocket 帧
     * @throws Exception 消息处理过程中发生的异常
     */
    @Override
    protected void channelRead0(ChannelHandlerContext ctx, TextWebSocketFrame msg) throws Exception {
        log.info("Message has arrived , Message: {}", msg.text());
        MessageDTO messageDTO = JSONUtil.toBean(msg.text(), MessageDTO.class);
        MessageTypeEnum type = MessageTypeEnum.of(messageDTO.getMessageType());
        log.info("messageDTO:{}",messageDTO);
        switch (type) {
            case ACK:
                processACK(messageDTO);
            case LOGOUT:
                processLogout(ctx, messageDTO);
            case HEART_BEAT:
                processHeartBeat(ctx, messageDTO);
            default:
                processIllgal(messageDTO);
        }
    }

    /**
     * 处理 ACK 类型消息。
     *
     * @param messageDTO 消息数据传输对象
     */
    private void processACK(MessageDTO messageDTO) {
        AckData ackData = JSONUtil.toBean(messageDTO.getData().toString(), AckData.class);
        log.info("ackData: {}", ackData);
        log.info("消息推送成功");
    }

    /**
     * 处理用户登出消息。
     * <p>
     * 收到登出请求后，将对应用户通道下线并关闭连接。
     *
     * @param ctx        当前通道上下文
     * @param messageDTO 消息数据传输对象
     */
    private void processLogout(ChannelHandlerContext ctx, MessageDTO messageDTO) {
        LogoutData logoutData = JSONUtil.toBean(messageDTO.getData().toString(), LogoutData.class);
        Integer userId = logoutData.getUserUuid();
        log.info("请求断开 {} 用户的链接...", userId);
        offLine(ctx);
        log.info("断开链接成功");
    }

    /**
     * 处理心跳消息。
     * <p>
     * 收到心跳后原样回复一条心跳消息，保持连接活跃。
     *
     * @param ctx 当前通道上下文
     * @param msg 原始心跳消息
     */
    private void processHeartBeat(ChannelHandlerContext ctx, MessageDTO msg) {
        log.info("Heart Beat Received");
        MessageDTO messageDTO = new MessageDTO(
            MessageTypeEnum.HEART_BEAT.getCode(), 
            msg.getData());
        TextWebSocketFrame frame = new TextWebSocketFrame(JSONUtil.toJsonStr(messageDTO));
        ctx.channel().writeAndFlush(frame); // 写入frame信息
    }

    /**
     * 处理不支持的消息类型。
     *
     * @param msg 消息数据传输对象
     * @throws MessageTypeException 当消息类型不受支持时抛出
     */
    private void processIllgal(MessageDTO msg) throws MessageTypeException {
        throw new MessageTypeException("不支持的消息格式");
    }


    /**
     * 处理通道上的异常。
     * 记录异常日志，并尝试将当前通道下线和关闭连接。
     *
     * @param ctx   当前通道上下文
     * @param cause 捕获到的异常
     * @throws Exception 异常处理过程中发生的异常
     */
    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        log.info("Exception Caught: {}", cause.getMessage());
        try{
            offLine(ctx);   
        } catch(Exception e) {
            log.error("关闭管道失败");
        }
    }


    /**
     * 通道激活回调。
     * 在 WebSocket 连接建立成功时触发，用于记录连接建立的日志。
     *
     * @param ctx 当前通道上下文
     * @throws Exception 处理激活事件时发生的异常
     */
    @Override
    public void channelActive(ChannelHandlerContext ctx) throws Exception {
        log.info("websocket has build");
    }

    /**
     * 通道关闭回调。
     * 在连接关闭时触发，负责将对应用户与通道从 {@link ChannelManage} 中移除并关闭连接。
     *
     * @param ctx 当前通道上下文
     * @throws Exception 处理关闭事件时发生的异常
     */
    @Override
    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
        log.info("web");
        offLine(ctx);
        super.channelInactive(ctx);
    }


    /**
     * 处理用户自定义事件。
     * 当前支持：
     * {@link IdleStateEvent}：检测连接空闲状态，并在读空闲超时后下线通道；
     * {@link WebSocketServerProtocolHandler.ServerHandshakeStateEvent}：在握手完成后校验 JWT 并维护用户与通道映射。
     * @param ctx 当前通道上下文
     * @param evt 触发的用户事件
     * @throws Exception 事件处理过程中发生的异常
     */
    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {
        if (evt instanceof IdleStateEvent) {
            IdleStateEvent event = (IdleStateEvent) evt;
            switch (event.state()){
                case READER_IDLE:
                    log.error("request overtime, close websocket connection{} , userID: {}",
                            ctx.channel().remoteAddress(),
                            ChannelManage.getUserIdByChannel(ctx.channel()));
                    offLine(ctx);
                    break;
                case WRITER_IDLE:
                    log.error("write idle overtime");
                case ALL_IDLE:
                    log.error("all idle overtime");
            }
        }

        // 将登录信息放入到 redis，用户与 netty 服务器的映射
        
        // 处理握手协议
        if (evt instanceof WebSocketServerProtocolHandler.ServerHandshakeStateEvent) {
            String uuid = NettyUtils.getAttr(ctx.channel(), NettyUtils.UID);
            String token = NettyUtils.getAttr(ctx.channel(), NettyUtils.TOKEN);
            if (!validateToken(uuid, token)) {
                // 认证不通过关闭连接
                log.info("HandShake request wrong: {}, token invalid", ctx.channel().remoteAddress());
                ctx.channel().close();
                return;
            }
            redisTemplate.opsForValue().set(UserConstants.USER_SESSION + uuid, InetAddress.getLocalHost().getHostAddress());
            Channel channel = ChannelManage.getChannelByUserID(uuid);
            if (channel != null) {
                ChannelManage.removeChannel(uuid);
                ChannelManage.removeUserId(channel);
                channel.close();
            }
            ChannelManage.addChannelUser(uuid, ctx.channel());
            ChannelManage.addUserChannel(uuid, ctx.channel());
            log.info("User Connect Success, Uuid: {} , Channel Address: {}", uuid, ctx.channel().remoteAddress());
        }
    }


    /**
     * 将当前通道对应的用户与 Channel 标记为下线并关闭连接。
     * <p>
     * 该方法会从 {@link ChannelManage} 中移除用户与 Channel 的双向映射，
     * 并在最后确保关闭当前 Channel。
     *
     * @param ctx 当前通道上下文
     */
    private void offLine(ChannelHandlerContext ctx) {
        // 下线
        String userId = ChannelManage.getUserIdByChannel(ctx.channel());
        try{
            ChannelManage.removeUserId(ctx.channel());
            if (userId != null) {
                ChannelManage.removeChannel(userId);
            }
        } catch (Exception e) {
            log.error("Error when offline channel, msg: {}", e.getMessage());
        } finally {
            if (ctx.channel() != null) {
                // 关闭连接
                ctx.channel().close();
            }
            redisTemplate.delete(UserConstants.USER_SESSION + userId);
        }
    }

    /**
     * 校验 JWT token 是否与指定用户 UUID 匹配。
     *
     * @param uuid  通道中保存的用户唯一标识
     * @param token WebSocket 握手时携带的 JWT token
     * @return 当 token 合法且 subject 与 uuid 一致时返回 {@code true}，否则返回 {@code false}
     * @throws JwtException 当 JWT 解析失败或非法时抛出
     */
    private boolean validateToken(String uuid, String token) throws JwtException {
        Claims claims = JwtUtils.parse(token);
        String userId = claims.getSubject();        
        return userId != null && userId.equals(uuid);
    }

}
