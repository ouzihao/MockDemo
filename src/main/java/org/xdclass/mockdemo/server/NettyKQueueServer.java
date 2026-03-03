package org.xdclass.mockdemo.server;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.*;
import io.netty.channel.kqueue.KQueueEventLoopGroup;
import io.netty.channel.kqueue.KQueueServerSocketChannel;
import io.netty.channel.socket.SocketChannel;
import io.netty.handler.codec.http.HttpObjectAggregator;
import io.netty.handler.codec.http.HttpServerCodec;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.xdclass.mockdemo.handler.NettyServerHandler;

@Component
public class NettyKQueueServer {

    @Autowired
    private NettyServerHandler nettyServerHandler;

    private EventLoopGroup bossGroup;
    private EventLoopGroup workerGroup;

    @Value("${netty.port:8082}")
    private int port;

    @PostConstruct
    public void start() {
        // M1 Max 优化：其实 workerThreads 不需要 * 2
        // 过多线程会导致上下文切换损耗，建议设为 CPU 核心数 (10) 或稍微多一点
        int workerThreads = Runtime.getRuntime().availableProcessors();

        bossGroup = new KQueueEventLoopGroup(1);
        workerGroup = new KQueueEventLoopGroup(workerThreads);

        new Thread(() -> {
            try {
                ServerBootstrap b = new ServerBootstrap();
                b.group(bossGroup, workerGroup)
                        .channel(KQueueServerSocketChannel.class)
                        // --- 关键调整点 1：增大连接队列 ---
                        // 6w QPS 意味着握手非常频繁，1024 可能不够，调大到 2048 或 4096
                        .option(ChannelOption.SO_BACKLOG, 8192)

                        // --- 关键调整点 2：允许端口重用 ---
                        // 这能有效解决 Connection reset 和端口耗尽问题
                        .option(ChannelOption.SO_REUSEADDR, true)

                        .childOption(ChannelOption.SO_KEEPALIVE, true)
                        .childOption(ChannelOption.TCP_NODELAY, true)

                        // --- 关键调整点 3：设置发送/接收缓冲区 ---
                        // 针对画像分析这种小报文，可以固定缓冲区大小，减少动态分配压力
                        .childOption(ChannelOption.SO_SNDBUF, 32 * 1024)
                        .childOption(ChannelOption.SO_RCVBUF, 32 * 1024)

                        .childHandler(new ChannelInitializer<SocketChannel>() {
                            @Override
                            protected void initChannel(SocketChannel ch) {
                                ChannelPipeline p = ch.pipeline();
                                p.addLast(new HttpServerCodec());
                                p.addLast(new HttpObjectAggregator(65536));
                                p.addLast(nettyServerHandler);

                                // --- 关键调整点 4：添加异常处理器 ---
                                // 解决你之前看到的 TailContext 报错，优雅处理连接重置
                                p.addLast(new ChannelInboundHandlerAdapter() {
                                    @Override
                                    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
                                        // 捕获 NativeIoException 或 Connection reset
                                        ctx.close();
                                    }
                                });
                            }
                        });

                System.out.println("Netty KQueue Server started on port: " + port);
                ChannelFuture f = b.bind(port).sync();
                f.channel().closeFuture().sync();
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                stop();
            }
        }).start();
    }

    @PreDestroy
    public void stop() {
        if (bossGroup != null) bossGroup.shutdownGracefully();
        if (workerGroup != null) workerGroup.shutdownGracefully();
    }
}
