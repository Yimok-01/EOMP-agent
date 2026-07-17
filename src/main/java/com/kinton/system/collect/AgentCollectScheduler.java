package com.kinton.system.collect;

import com.kinton.system.client.DataReportClient;
import com.kinton.system.config.AgentProperties;
import com.kinton.system.config.SshProperties;
import com.kinton.system.util.OshiMonitorUtil;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * Agent 统一采集调度器 — 按配置的间隔周期采集各项指标并上报服务端
 * <p>
 * 替代原有的 XXL-Job 任务（collectMetric / JvmMetricsTask / httpHealthCheckJob / PortCheck），
 * 使用 Spring @Scheduled 简单定时执行，各类采集间隔分别在 {@link AgentProperties.Schedule} 中配置。
 */
@Slf4j
@Component
public class AgentCollectScheduler {

    @Resource
    private DataReportClient dataReportClient;

    @Resource
    private AgentProperties agentProperties;

    @Resource
    private MeterRegistry meterRegistry;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Resource
    private SshProperties sshProperties;

    @Resource
    private FileMonitorService fileMonitorService;

    // ===================== 系统指标采集 =====================

    @Scheduled(fixedRateString = "#{@agentProperties.schedule.systemMetricsMs}")
    public void collectSystemMetrics() {
        String hostIp = agentProperties.getHost();
        try {
            // 从服务端获取资产 ID（跳过未注册的资产）
            Long assetId = dataReportClient.fetchAssetId(hostIp);
            if (assetId == null) {
                log.warn("【Agent采集】未找到IP为 {} 的资产，跳过系统指标采集", hostIp);
                return;
            }

            ServerMetricDTO metric = new ServerMetricDTO();
            metric.setAssetId(assetId);
            metric.setIp(hostIp);
            metric.setHostname(OshiMonitorUtil.getHostName());
            metric.setCollectTime(LocalDateTime.now());

            metric.setCpuUsage(OshiMonitorUtil.getCpuUsage());
            metric.setMemUsage(OshiMonitorUtil.getMemUsage());
            metric.setDiskUsage(OshiMonitorUtil.getDiskUsage());

            double[] load = OshiMonitorUtil.getSystemLoad();
            metric.setLoad1(BigDecimal.valueOf(load[0]).setScale(2, RoundingMode.HALF_UP));
            metric.setLoad5(BigDecimal.valueOf(load[1]).setScale(2, RoundingMode.HALF_UP));
            metric.setLoad15(BigDecimal.valueOf(load[2]).setScale(2, RoundingMode.HALF_UP));

            long[] net = OshiMonitorUtil.getNetworkTraffic();
            metric.setNetIn(net[0]);
            metric.setNetOut(net[1]);

            long[] diskIo = OshiMonitorUtil.getDiskIoSpeed();
            metric.setDiskReadSpeed(diskIo[0]);
            metric.setDiskWriteSpeed(diskIo[1]);

            boolean success = dataReportClient.reportServerMetric(metric);
            if (success) {
                log.info("【Agent采集】系统指标上报成功: CPU={}%, MEM={}%, DISK={}%",
                        metric.getCpuUsage(), metric.getMemUsage(), metric.getDiskUsage());
            } else {
                log.warn("【Agent采集】系统指标上报失败");
            }
        } catch (Exception e) {
            log.error("【Agent采集】系统指标采集异常", e);
        }
    }

    // ===================== JVM 指标采集 =====================

    @Scheduled(fixedRateString = "#{@agentProperties.schedule.jvmMetricsMs}")
    public void collectJvmMetrics() {
        String ipAddress = agentProperties.getHost();
        try {
            JvmMetricDTO metric = new JvmMetricDTO();
            metric.setCollectTime(LocalDateTime.now());

            // 堆内存
            metric.setHeapUsed(sumGaugeValue("jvm.memory.used", "area", "heap"));
            metric.setHeapMax(sumGaugeValue("jvm.memory.max", "area", "heap"));
            metric.setNonHeapUsed(sumGaugeValue("jvm.memory.used", "area", "nonheap"));

            // 线程
            metric.setThreadCount(gaugeInt("jvm.threads.live"));
            metric.setThreadPeak(gaugeInt("jvm.threads.peak"));

            // 类加载
            metric.setClassLoaded(gaugeInt("jvm.classes.loaded"));
            metric.setClassUnloaded(gaugeInt("jvm.classes.unloaded", 0));

            // GC
            long youngGcCount = 0, youngGcTime = 0, oldGcCount = 0, oldGcTime = 0;
            for (Timer timer : meterRegistry.find("jvm.gc.pause").timers()) {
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

            metric.setGcRate(calculateGcFrequency(metric, ipAddress));
            metric.setHostIp(ipAddress);

            boolean success = dataReportClient.reportJvmMetric(metric);
            if (success) {
                log.info("【Agent采集】JVM指标上报成功: heap={}, threads={}, gcRate={}/min",
                        metric.getHeapUsed(), metric.getThreadCount(), metric.getGcRate());
            } else {
                log.warn("【Agent采集】JVM指标上报失败");
            }
        } catch (Exception e) {
            log.error("【Agent采集】JVM指标采集异常", e);
        }
    }

    // ===================== HTTP 探活 =====================

    @Value("${server.port}")
    private int serverPort;

    @Scheduled(fixedRateString = "#{@agentProperties.schedule.httpHealthMs}")
    public void checkHttpHealth() {
        // 从配置类获取 host，端口直接从 server.port 取
        String checkUrl = "http://" + agentProperties.getHost() + ":" + serverPort + "/actuator/health";
        List<String> checkUrls = java.util.Collections.singletonList(checkUrl);

        for (String url : checkUrls) {
            HttpHealthResultDTO result = new HttpHealthResultDTO();
            result.setUrl(url);
            long start = System.currentTimeMillis();

            try {
                org.springframework.web.client.RestTemplate rt =
                        new org.springframework.web.client.RestTemplate();
                org.springframework.http.ResponseEntity<String> response =
                        rt.getForEntity(url, String.class);

                result.setResponseTimeMs(System.currentTimeMillis() - start);
                result.setHttpStatus(response.getStatusCodeValue());

                if (response.getStatusCode().is2xxSuccessful()
                        && response.getBody() != null
                        && response.getBody().contains("UP")) {
                    result.setStatus(0);
                    result.setMessage("服务正常");
                } else {
                    result.setStatus(1);
                    result.setMessage("响应异常: HTTP " + response.getStatusCodeValue());
                }
            } catch (Exception e) {
                result.setResponseTimeMs(System.currentTimeMillis() - start);
                result.setStatus(1);
                result.setMessage("连接失败: " + e.getMessage());
            }

            result.setIp(extractHost(url));
            dataReportClient.reportHttpHealthResult(result);
            log.info("【Agent采集】HTTP健康检测: url={}, status={}", url, result.getStatus());
        }
    }

    // ===================== 端口检测 =====================

    @Scheduled(fixedRateString = "#{@agentProperties.schedule.portCheckMs}")
    public void checkPorts() {
        // 获取所有启用资产及其端口列表
        List<Map<String, Object>> assetPorts = dataReportClient.fetchAllAssetPorts();
        if (assetPorts == null || assetPorts.isEmpty()) {
            log.debug("【Agent采集】无待检测的资产端口");
            return;
        }

        log.info("【Agent采集】开始全量端口扫描，共 {} 个资产", assetPorts.size());
        int aliveCount = 0, deadCount = 0;

        for (Map<String, Object> asset : assetPorts) {
            String ip = (String) asset.get("ip");
            String hostname = (String) asset.get("hostname");
            Long assetId = asset.get("assetId") instanceof Number
                    ? ((Number) asset.get("assetId")).longValue() : null;
            String businessLine = (String) asset.get("businessLine");
            List<Object> ports = (List<Object>) asset.get("ports");

            if (ip == null || ports == null || ports.isEmpty()) continue;

            for (Object portObj : ports) {
                Long port = portObj instanceof Number ? ((Number) portObj).longValue() : null;
                if (port == null || port <= 0) continue;

                int status;
                String message;
                try (Socket socket = new Socket()) {
                    socket.connect(new InetSocketAddress(ip, port.intValue()), 3000);
                    status = 0;
                    message =hostname+ ":"+ port+"端口存活";
                    aliveCount++;
                } catch (Exception e) {
                    status = 1;
                    message =hostname+ ":"+port+"端口未存活: " + e.getMessage();
                    log.debug("【Agent采集】端口连接失败 {}:{} - {}", ip, port, e.getClass().getSimpleName() + ": " + e.getMessage());
                    deadCount++;
                }

                PortCheckResultDTO result = new PortCheckResultDTO();
                result.setAssetId(assetId);
                result.setIp(ip);
                result.setHostname(hostname);
                result.setPort(port);
                result.setStatus(status);
                result.setMessage(message);
                result.setBusinessLine(businessLine);
                dataReportClient.reportPortCheckResult(result);

                if (status == 0) {
                    log.debug("【Agent采集】端口存活: {}:{}", ip, port);
                } else {
                    log.warn("【Agent采集】端口异常: {}:{} - {}", ip, port, message);
                }
            }
        }
        log.info("【Agent采集】端口扫描完成，存活: {}，异常: {}", aliveCount, deadCount);
    }

    // ===================== 文件监控 =====================

    @Scheduled(fixedRateString = "#{@agentProperties.schedule.fileMonitorMs}")
    public void checkFileMonitor() {
        String hostIp = agentProperties.getHost();
        log.debug("【Agent采集】开始文件监控检查，hostIp={}", hostIp);
        try {
            fileMonitorService.checkAllRules();
        } catch (Exception e) {
            log.error("【Agent采集】文件监控异常", e);
        }
    }

    // ===================== 工具方法 =====================

    private Long sumGaugeValue(String name, String tagKey, String tagValue) {
        Collection<io.micrometer.core.instrument.Gauge> gauges =
                meterRegistry.find(name).tag(tagKey, tagValue).gauges();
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

        Long lastYoung = (Long) redisTemplate.opsForValue().get(youngKey);
        Long lastOld = (Long) redisTemplate.opsForValue().get(oldKey);

        if (lastYoung == null || lastOld == null) {
            redisTemplate.opsForValue().set(youngKey, currentYoungCount);
            redisTemplate.opsForValue().set(oldKey, currentOldCount);
            return BigDecimal.ZERO;
        }

        long youngDelta = Math.max(currentYoungCount - lastYoung, 0);
        long oldDelta = Math.max(currentOldCount - lastOld, 0);

        redisTemplate.opsForValue().set(youngKey, currentYoungCount);
        redisTemplate.opsForValue().set(oldKey, currentOldCount);

        long totalDelta = youngDelta + oldDelta;
        long intervalMinutes = agentProperties.getSchedule().getJvmMetricsMs() / 60_000;
        if (intervalMinutes < 1) intervalMinutes = 1;
        return BigDecimal.valueOf(totalDelta)
                .divide(BigDecimal.valueOf(intervalMinutes), 2, RoundingMode.HALF_UP);
    }

    private String extractHost(String url) {
        try {
            return new java.net.URL(url).getHost();
        } catch (Exception e) {
            return url;
        }
    }
}
