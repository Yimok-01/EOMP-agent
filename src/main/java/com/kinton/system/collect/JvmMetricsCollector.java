package com.kinton.system.collect;

import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.lang.management.*;
import java.util.List;

/**
 * JVM 指标注册器 — 通过 Micrometer 注册 JVM 指标 Gauge
 */
@Slf4j
@Service
public class JvmMetricsCollector {

    @Resource
    private MeterRegistry meterRegistry;

    @PostConstruct
    public void init() {
        registerJvmMetrics();
        log.info("【Agent】JVM 指标监控初始化完成");
    }

    private void registerJvmMetrics() {
        MemoryMXBean memoryMXBean = ManagementFactory.getMemoryMXBean();
        ThreadMXBean threadMXBean = ManagementFactory.getThreadMXBean();
        ClassLoadingMXBean classLoadingMXBean = ManagementFactory.getClassLoadingMXBean();
        List<GarbageCollectorMXBean> gcMXBeans = ManagementFactory.getGarbageCollectorMXBeans();

        Gauge.builder("agent.jvm.heap.used", memoryMXBean, m -> m.getHeapMemoryUsage().getUsed())
                .description("Agent-JVM堆内存使用量").register(meterRegistry);
        Gauge.builder("agent.jvm.heap.max", memoryMXBean, m -> m.getHeapMemoryUsage().getMax())
                .description("Agent-JVM堆内存最大值").register(meterRegistry);
        Gauge.builder("agent.jvm.nonheap.used", memoryMXBean, m -> m.getNonHeapMemoryUsage().getUsed())
                .description("Agent-JVM非堆内存使用量").register(meterRegistry);
        Gauge.builder("agent.jvm.threads.count", threadMXBean, ThreadMXBean::getThreadCount)
                .description("Agent-JVM活跃线程数").register(meterRegistry);
        Gauge.builder("agent.jvm.threads.peak", threadMXBean, ThreadMXBean::getPeakThreadCount)
                .description("Agent-JVM峰值线程数").register(meterRegistry);
        Gauge.builder("agent.jvm.classes.loaded", classLoadingMXBean, ClassLoadingMXBean::getLoadedClassCount)
                .description("Agent-JVM已加载类数量").register(meterRegistry);
        Gauge.builder("agent.jvm.classes.unloaded", classLoadingMXBean, ClassLoadingMXBean::getUnloadedClassCount)
                .description("Agent-JVM已卸载类数量").register(meterRegistry);

        for (GarbageCollectorMXBean gcBean : gcMXBeans) {
            String gcName = gcBean.getName().toLowerCase().replace(" ", "_");
            Gauge.builder("agent.jvm.gc.count", gcBean, GarbageCollectorMXBean::getCollectionCount)
                    .tag("gc", gcName).description("Agent-JVM GC次数").register(meterRegistry);
            Gauge.builder("agent.jvm.gc.time", gcBean, GarbageCollectorMXBean::getCollectionTime)
                    .tag("gc", gcName).description("Agent-JVM GC总耗时(ms)").register(meterRegistry);
        }
    }
}
