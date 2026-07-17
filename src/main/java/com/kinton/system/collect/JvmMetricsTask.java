package com.kinton.system.collect;

import com.kinton.system.client.DataReportClient;
import com.kinton.system.config.AgentProperties;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.concurrent.TimeUnit;

/**
 * JVM 指标采集 — 采集本机 JVM 堆/GC/线程等指标并上报服务端
 * <p>
 * 原服务端 XXL-Job handler: JvmMetricsTask
 * 迁移后：采集 → DataReportClient.post → 服务端 /monitor/jvm/metrics/receive
 */
@Slf4j
@Component
public class JvmMetricsTask {

    @Resource
    private DataReportClient dataReportClient;

    @Resource
    private AgentProperties agentProperties;

    @Resource
    private MeterRegistry meterRegistry;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    public void collectJvmMetrics() {
        String ipAddress = agentProperties.getHost();
        log.debug("【Agent采集】开始采集JVM指标, host={}", ipAddress);

        try {
            JvmMetricDTO metric = new JvmMetricDTO();
            metric.setCollectTime(LocalDateTime.now());

            // 堆内存指标
            metric.setHeapUsed(sumGaugeValue("jvm.memory.used", "area", "heap"));
            metric.setHeapMax(sumGaugeValue("jvm.memory.max", "area", "heap"));
            metric.setNonHeapUsed(sumGaugeValue("jvm.memory.used", "area", "nonheap"));

            // 线程指标
            metric.setThreadCount(gaugeInt("jvm.threads.live"));
            metric.setThreadPeak(gaugeInt("jvm.threads.peak"));

            // 类加载指标
            metric.setClassLoaded(gaugeInt("jvm.classes.loaded"));
            metric.setClassUnloaded(gaugeInt("jvm.classes.unloaded", 0));

            // GC 指标
            long youngGcCount = 0, youngGcTime = 0, oldGcCount = 0, oldGcTime = 0;
            for (io.micrometer.core.instrument.Timer timer : meterRegistry.find("jvm.gc.pause").timers()) {
                String action = timer.getId().getTag("action");
                long count = timer.count();
                long totalTime = (long) timer.totalTime(TimeUnit.MILLISECONDS);
                if ("end of minor GC".equals(action)) {
                    youngGcCount += count;
                    youngGcTime += totalTime;
                } else if ("end of major GC".equals(action)) {
                    oldGcCount += count;
                    oldGcTime += totalTime;
                }
            }
            metric.setGcYoungCount(youngGcCount);
            metric.setGcYoungTime(youngGcTime);
            metric.setGcOldCount(oldGcCount);
            metric.setGcOldTime(oldGcTime);

            // GC 频率
            BigDecimal gcRate = calculateGcFrequency(metric, ipAddress);
            metric.setGcRate(gcRate);
            metric.setHostIp(ipAddress);

            // 上报服务端
            boolean success = dataReportClient.reportJvmMetric(metric);
            if (success) {
                log.info("【Agent采集】JVM指标上报成功: heap={}, threads={}, gcRate={}/min",
                        metric.getHeapUsed(), metric.getThreadCount(), gcRate);
            } else {
                log.warn("【Agent采集】JVM指标上报失败");
            }
        } catch (Exception e) {
            log.error("【Agent采集】JVM指标采集异常", e);
        }
    }

    private Long sumGaugeValue(String name, String tagKey, String tagValue) {
        Collection<io.micrometer.core.instrument.Gauge> gauges = meterRegistry.find(name).tag(tagKey, tagValue).gauges();
        if (gauges.isEmpty()) return null;
        return gauges.stream().mapToLong(g -> (long) g.value()).sum();
    }

    private Integer gaugeInt(String name) {
        io.micrometer.core.instrument.Gauge gauge = meterRegistry.find(name).gauge();
        return gauge != null ? (int) gauge.value() : null;
    }

    private int gaugeInt(String name, int defaultValue) {
        Integer val = gaugeInt(name);
        return val != null ? val : defaultValue;
    }

    @SuppressWarnings("unchecked")
    private BigDecimal calculateGcFrequency(JvmMetricDTO metric, String ipAddress) {
        String redisKey = "jvm:gc:last:" + ipAddress;
        String youngKey = redisKey + ":youngCount";
        String oldKey = redisKey + ":oldCount";

        Long currentYoungCount = metric.getGcYoungCount() != null ? metric.getGcYoungCount() : 0L;
        Long currentOldCount = metric.getGcOldCount() != null ? metric.getGcOldCount() : 0L;

        Long lastGcYoungCount = (Long) redisTemplate.opsForValue().get(youngKey);
        Long lastGcOldCount = (Long) redisTemplate.opsForValue().get(oldKey);

        if (lastGcYoungCount == null || lastGcOldCount == null) {
            redisTemplate.opsForValue().set(youngKey, currentYoungCount);
            redisTemplate.opsForValue().set(oldKey, currentOldCount);
            return BigDecimal.ZERO;
        }

        long youngGcDelta = Math.max(currentYoungCount - lastGcYoungCount, 0);
        long oldGcDelta = Math.max(currentOldCount - lastGcOldCount, 0);

        redisTemplate.opsForValue().set(youngKey, currentYoungCount);
        redisTemplate.opsForValue().set(oldKey, currentOldCount);

        long totalDelta = youngGcDelta + oldGcDelta;
        return BigDecimal.valueOf(totalDelta)
                .divide(BigDecimal.valueOf(5), 2, RoundingMode.HALF_UP);
    }
}
