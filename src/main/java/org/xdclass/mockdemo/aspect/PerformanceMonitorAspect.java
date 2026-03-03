package org.xdclass.mockdemo.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

@Aspect
@Component
@Slf4j
public class PerformanceMonitorAspect {

    // 存储每个方法的统计信息
    private final Map<String, MethodStats> statsMap = new ConcurrentHashMap<>();

    // 内部类用于统计
    private static class MethodStats {
        AtomicLong totalCount = new AtomicLong(0);
        AtomicLong totalTime = new AtomicLong(0);
        AtomicReference<Long> lastLogTime = new AtomicReference<>(System.currentTimeMillis());
        AtomicLong periodCount = new AtomicLong(0);
        AtomicLong periodTime = new AtomicLong(0);
    }

    public PerformanceMonitorAspect() {
        log.info("PerformanceMonitorAspect initialized");
    }

    /**
     * 监控 Service 层业务逻辑 (Java 逻辑)
     * 使用 WelfareService+ 匹配接口及其所有子类/实现类
     */
    @Around("execution(* org.xdclass.mockdemo.welfare.service.WelfareService+.*(..))")
    public Object monitorService(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.nanoTime();
        String methodName = "Service:" + joinPoint.getSignature().getName();
        try {
            return joinPoint.proceed();
        } finally {
            long duration = System.nanoTime() - start;
            updateStats(methodName, duration);
        }
    }

    /**
     * 监控 Kafka 消费者 (Kafka 传输 + 数据库写入)
     */
    @Around("execution(* org.xdclass.mockdemo.welfare.consumer.WelfareOrderConsumer.consumeOrder(..))")
    public Object monitorConsumer(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.nanoTime();
        String methodName = "Consumer:" + joinPoint.getSignature().getName();
        try {
            return joinPoint.proceed();
        } finally {
            long duration = System.nanoTime() - start;
            updateStats(methodName, duration);
        }
    }

    private void updateStats(String methodName, long durationNanos) {
        MethodStats stats = statsMap.computeIfAbsent(methodName, k -> new MethodStats());

        long count = stats.totalCount.incrementAndGet();
        long time = stats.totalTime.addAndGet(durationNanos);

        long pCount = stats.periodCount.incrementAndGet();
        long pTime = stats.periodTime.addAndGet(durationNanos);

        // 每1000次或每5秒打印
        long now = System.currentTimeMillis();
        long last = stats.lastLogTime.get();

        if (now - last >= 5000 || pCount >= 1000) {
            if (stats.lastLogTime.compareAndSet(last, now)) {
                // 获取当前周期数据并重置
                long currentPeriodCount = stats.periodCount.getAndSet(0);
                long currentPeriodTime = stats.periodTime.getAndSet(0);

                if (currentPeriodCount > 0) {
                    double avgTimeMs = (currentPeriodTime / 1_000_000.0) / currentPeriodCount;
                    double timeSpan = (now - last) / 1000.0;
                    if (timeSpan <= 0) timeSpan = 0.001; // avoid division by zero
                    double tps = (double) currentPeriodCount / timeSpan;
                    String logMsg = String.format("【性能监控】[%s] %.2f秒内处理: %d条 | TPS: %.2f | 平均耗时: %.2fms | 总处理: %d条",
                            methodName, timeSpan, currentPeriodCount, tps, avgTimeMs, count);
                    log.info(logMsg);
                }
            }
        }
    }
}
