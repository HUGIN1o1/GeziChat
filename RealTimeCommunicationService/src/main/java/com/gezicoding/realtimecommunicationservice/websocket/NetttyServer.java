package com.gezicoding.realtimecommunicationservice.websocket;

import java.net.InetAddress;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;

import com.alibaba.nacos.api.exception.NacosException;
import com.alibaba.nacos.api.naming.NamingService;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.codec.http.HttpObjectAggregator;
import io.netty.handler.codec.http.HttpServerCodec;
import io.netty.handler.codec.http.websocketx.WebSocketServerProtocolHandler;
import io.netty.handler.logging.LogLevel;
import io.netty.handler.logging.LoggingHandler;
import io.netty.handler.stream.ChunkedWriteHandler;
import io.netty.handler.timeout.IdleStateHandler;
import io.netty.util.NettyRuntime;
import io.netty.util.concurrent.Future;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.net.UnknownHostException;

import com.alibaba.cloud.nacos.NacosServiceManager;

import org.springframework.beans.factory.annotation.Autowired;

/**
 * @description: 在spirngboot里面启动netty服务
 * @author：hugin1_1 邮箱：hugin1_1@sina.com
 * @date: 2025/8/13
 */
@Configuration
@Slf4j
@RequiredArgsConstructor
public class NetttyServer {

    @Autowired
    private StringRedisTemplate redisTemplate;
    /**
     * 端口
     */
    @Value("${netty.port}")
    private int port;

    /**
     * 服务名称
     */
    @Value("${netty.name}")
    private String name;

    @Autowired
    private NacosServiceManager nacosServiceManager;

    // discoveryClient 服务发现客户端
    private final DiscoveryClient discoveryClient;

    private NioEventLoopGroup bossGroup = new NioEventLoopGroup(1);
    private NioEventLoopGroup workerGroup = new NioEventLoopGroup(NettyRuntime.availableProcessors());

    /**
     * 启动WebSocket服务
     * @throws InterruptedException
     */
    @PostConstruct
    public void start() throws InterruptedException, NacosException, UnknownHostException {
        run();
        NamingService namingService = nacosServiceManager.getNamingService();
        namingService.registerInstance(this.name, InetAddress.getLocalHost().getHostAddress(), this.port);
        log.info("WebSocket服务成功启动");
    }

    /**
     * 运行WebSocket服务, 配置Handler   
     * @throws InterruptedException
     */
    public void run() throws InterruptedException {
        ServerBootstrap serverBootstrap = new ServerBootstrap();
        serverBootstrap.group(bossGroup, workerGroup)
                .channel(NioServerSocketChannel.class)
                .option(ChannelOption.SO_BACKLOG, 128)
                .childOption(ChannelOption.SO_KEEPALIVE, true)
                .handler(new LoggingHandler(LogLevel.INFO))
                .childHandler(new ChannelInitializer<SocketChannel>() {
                    @Override
                    protected void initChannel(SocketChannel socketChannel) throws Exception {
                        ChannelPipeline pipeline = socketChannel.pipeline();
                        pipeline.addLast(new IdleStateHandler(5 * 60, 0, 0));
                        pipeline.addLast(new HttpServerCodec());
                        pipeline.addLast(new ChunkedWriteHandler());
                        pipeline.addLast(new HttpObjectAggregator(8192));
                        pipeline.addLast(new WebSocketTokenAuthHeader());
                        pipeline.addLast(new WebSocketServerProtocolHandler("/api/v1/netty"));
                        pipeline.addLast(new MessageInboundHandler(redisTemplate));
                    }
                });
        serverBootstrap.bind(port).sync();
    }


    @PreDestroy
    public void destroy() throws NacosException {  
        Future<?> bossFuture = bossGroup.shutdownGracefully();
        Future<?> workerFuture = workerGroup.shutdownGracefully();
        bossFuture.syncUninterruptibly();
        workerFuture.syncUninterruptibly();
        log.info("WebSocket服务成功关闭");
    }
}
