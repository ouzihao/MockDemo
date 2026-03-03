package org.xdclass.mockdemo.client;



import io.netty.channel.nio.NioEventLoopGroup;
import org.redisson.Redisson;
import org.redisson.api.RAtomicLong;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;
import org.redisson.config.TransportMode;
import org.redisson.misc.CompletableFutureWrapper;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

// 按两次 Shift 打开“随处搜索”对话框并输入 `show whitespaces`，
// 然后按 Enter 键。现在，您可以在代码中看到空格字符。
public class RedissonClientMain {

    private static final ExecutorService worker = Executors.newFixedThreadPool(1, (r -> {
        Thread thread = new Thread(r);
        thread.setName("worker-thread-" + thread.getId());
        return thread;
    }));

    private static final ExecutorService printer = Executors.newFixedThreadPool(1, (r -> {
        Thread thread = new Thread(r);
        thread.setName("printer-thread-" + thread.getId());
        return thread;
    }));

    public static void main(String[] args) throws InterruptedException {


        int requests = Integer.parseInt(args[0]) ;

        int connections = args.length > 1 ? Integer.parseInt(args[1]) : 1;

        int threads = args.length > 2 ? Integer.parseInt(args[2]) : 1;

        Config config = new Config();

        NioEventLoopGroup group = new NioEventLoopGroup(threads);


        config.setTransportMode(TransportMode.NIO); // 默认是NIO的方式
        config.useSingleServer()
                //可以用"rediss://"来启用SSL连接，前缀必须是redis:// or rediss://
                .setAddress("redis://172.16.8.128:6379")
                .setTcpNoDelay(false)
                .setConnectionPoolSize(connections)
                .setConnectionMinimumIdleSize(connections)
//                .setPassword("123456")
        ;
        config.setThreads(threads);
        config.setNettyThreads(threads);
        config.setEventLoopGroup(group);



        RedissonClient redissonClient = Redisson.create(config);

        RAtomicLong key = redissonClient.getAtomicLong("count");

        key.set(0);

        Result result = getResult(requests, key, redissonClient);

        long delta = result.end - result.start;

        Thread.sleep(1000);
        System.out.println( "总计: " + requests + "次"  );
        System.out.println( "成功: " + result.countSuccess[0] + "次"  );
        System.out.println( "总计: " + delta + "毫秒"  );
        System.out.println( "QPS: " + requests * 1000L / delta + "次/秒"  );

        System.exit(0);

    }

    private static Result getResult(int requests, RAtomicLong key, RedissonClient redissonClient) throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(requests);
        int[] countSuccess = new int[1];
        long start = System.currentTimeMillis();
        //背压计数器
//        AtomicInteger backpressure = new AtomicInteger(20000);
        for(int i = 0; i < requests; i++)
        {
            CompletableFutureWrapper<Long> future = ( CompletableFutureWrapper<Long> ) key.incrementAndGetAsync();
//            backpressure.decrementAndGet();

            worker.execute( () -> {
                try {
                    Long result = future.get();
                    latch.countDown();
//                    backpressure.incrementAndGet();
                    countSuccess[0]++;
                    if( countSuccess[0] % 10000 == 0 ){
                        printer.execute( () -> {
                            System.out.println( "第" + result + "次请求") ;
                        });}
                } catch (InterruptedException | ExecutionException e) {
                    latch.countDown();
//                    backpressure.incrementAndGet();
                    printer.execute( () -> {
                        System.out.println( "异常：" + e.getLocalizedMessage()) ;
                    });
                }
            });

//            while(backpressure.get() <= 0)
//            {
//                Thread.yield();
//            }
        }

        latch.await();
        long end = System.currentTimeMillis();

        redissonClient.getConfig().getEventLoopGroup().shutdownGracefully();
        redissonClient.shutdown();
        return new Result(countSuccess, start, end);
    }

    private static Result getResultSync(int requests, RAtomicLong key, RedissonClient redissonClient) throws InterruptedException {

        int[] countSuccess = new int[1];
        long start = System.currentTimeMillis();

        for(int i = 0; i < requests; i++)
        {
            countSuccess[0] = (int) key.incrementAndGet();
            printer.execute( () -> {
                System.out.println( "第" + countSuccess[0] + "次请求") ;
            });
        }


        long end = System.currentTimeMillis();

        redissonClient.getConfig().getEventLoopGroup().shutdownGracefully();
        redissonClient.shutdown();
        return new Result(countSuccess, start, end);
    }

    private static class Result {
        public final int[] countSuccess;
        public final long start;
        public final long end;

        public Result(int[] countSuccess, long start, long end) {
            this.countSuccess = countSuccess;
            this.start = start;
            this.end = end;
        }
    }
}