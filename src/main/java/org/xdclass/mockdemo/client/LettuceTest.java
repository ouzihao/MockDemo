package org.xdclass.mockdemo.client;

import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.apache.commons.pool2.impl.GenericObjectPoolConfig;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceClientConfiguration;
import org.springframework.data.redis.connection.lettuce.LettucePoolingClientConfiguration;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericToStringSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class LettuceTest {

    private static final ExecutorService workder = Executors.newFixedThreadPool(1000,
            (r)->{
                Thread thread = new Thread(r);
                thread.setName("Thread-workder-" + thread.getId());
                return thread;
            });

    private static final ExecutorService printer = Executors.newFixedThreadPool(1,
            (r)->{
                Thread thread = new Thread(r);
                thread.setName("Thread-printer-" + thread.getId());
                return thread;
            });

    public static void main(String[] args) throws InterruptedException {

        int requests = args.length > 0 ? Integer.parseInt(args[0]) : 1000;

        GenericObjectPoolConfig poolConfig = new GenericObjectPoolConfig();
        poolConfig.setMaxTotal(1000);
        poolConfig.setMaxIdle(1000);
        poolConfig.setMinIdle(1000);

        LettuceClientConfiguration clientConfig = LettucePoolingClientConfiguration.builder()
                .poolConfig(poolConfig)
                .build();

        LettuceConnectionFactory factory = new LettuceConnectionFactory(new RedisStandaloneConfiguration("127.0.0.1", 6379), clientConfig);
        factory.setEagerInitialization(true);
        factory.setShareNativeConnection(false); // Disable sharing to force pooling usage


        factory.afterPropertiesSet();



        // 创建 RedisTemplate
        RedisTemplate<String, Long> redisTemplate = new RedisTemplate<>();
        redisTemplate.setConnectionFactory(factory);



        // 配置StringRedisSerializer
        StringRedisSerializer stringRedisSerializer = new StringRedisSerializer();
        redisTemplate.setKeySerializer(stringRedisSerializer);
        redisTemplate.setValueSerializer(new GenericToStringSerializer<>(Long.class));
        redisTemplate.setHashKeySerializer(stringRedisSerializer);
        redisTemplate.setHashValueSerializer(stringRedisSerializer);
        redisTemplate.afterPropertiesSet(); // 重要：调用afterPropertiesSet方法以确保配置生效


        // 存储一个字符串值
        redisTemplate.opsForValue().set("count", 0L);

        // 获取存储的值
        Long value = redisTemplate.opsForValue().get("count");
        System.out.println("获取的值: " + value);

        // 设置带有过期时间的值
//        redisTemplate.opsForValue().set("key2", "value2", 10, TimeUnit.SECONDS);
        CountDownLatch latch = new CountDownLatch(requests);
        long begin = System.currentTimeMillis();
        for (int i = 0; i < requests; i++)
        {

            workder.execute(()->{
                Long count = redisTemplate.opsForValue().increment("count", 1L);
                latch.countDown();
                printer.execute(()->{
                    if(count % 100000 == 0) {
                        System.out.println("count: " + count);
                    }
                });
            });
        }
        latch.await();
        long end = System.currentTimeMillis();

        long delta = end - begin;

        System.out.println("总计" + requests+"次请求");
        System.out.println("总计耗时" + delta + "ms");
        System.out.println("平均耗时" + delta / requests + "ms");
        System.out.println("QPS:" + requests * 1000L / delta);



        // 检查键是否存在
//        boolean exists = redisTemplate.hasKey("key1");
//        System.out.println("key1 是否存在: " + exists);

        System.exit(0);


    }
}