package org.xdclass.mockdemo;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.xdclass.mockdemo.server.NettyKQueueServer;

@SpringBootApplication
public class MockDemoApplication {

    public static void main(String[] args) {



        SpringApplication app = new SpringApplication(MockDemoApplication.class);
        // 如果配置文件没写，也可以代码强制关闭 Web 环境
        // app.setWebApplicationType(WebApplicationType.NONE);
        app.run(args);

    }

//    /**
//     * 使用 CommandLineRunner 在 Spring 容器启动完成后
//     * 自动触发 Netty 服务器的启动逻辑
//     */
//    @Bean
//    public CommandLineRunner schedulerRunner(NettyKQueueServer nettyServer) {
//        return args -> {
//            System.out.println("Spring 上下文加载完成，正在启动 Netty 服务...");
//            nettyServer.start();
//        };
//    }

}
