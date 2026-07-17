package com.kinton.system.collect;

import com.kinton.system.client.DataReportClient;
import com.kinton.system.config.AgentProperties;
import com.kinton.system.util.OshiMonitorUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

/**
 * OSHI 系统指标采集 — 采集本机 CPU/内存/磁盘/网络等指标并上报服务端
 * <p>
 * 原服务端 XXL-Job handler: collectMetric
 * 迁移后：采集 → DataReportClient.post → 服务端 /monitor/receive
 */
@Slf4j
@Service
public class MonitorCollectService {

    @Resource
    private DataReportClient dataReportClient;

    @Resource
    private AgentProperties agentProperties;

    public void collectMetric() {
        String hostIp = agentProperties.getHost();
        log.debug("【Agent采集】开始采集系统指标, host={}", hostIp);


        try {
            Long assetId = dataReportClient.fetchAssetId(hostIp);
            if (assetId == null) {
                log.warn("【Agent采集】未找到IP为 {} 的资产，跳过本次采集", hostIp);
                return;}

            ServerMetricDTO metric = new ServerMetricDTO();
            metric.setAssetId(assetId);
            metric.setIp(hostIp);
            metric.setHostname(OshiMonitorUtil.getHostName());
            metric.setCollectTime(LocalDateTime.now());

            // 1. CPU
            metric.setCpuUsage(OshiMonitorUtil.getCpuUsage());
            // 2. 内存
            metric.setMemUsage(OshiMonitorUtil.getMemUsage());
            // 3. 磁盘
            metric.setDiskUsage(OshiMonitorUtil.getDiskUsage());
            // 4. 负载
            double[] load = OshiMonitorUtil.getSystemLoad();
            metric.setLoad1(BigDecimal.valueOf(load[0]).setScale(2, RoundingMode.HALF_UP));
            metric.setLoad5(BigDecimal.valueOf(load[1]).setScale(2, RoundingMode.HALF_UP));
            metric.setLoad15(BigDecimal.valueOf(load[2]).setScale(2, RoundingMode.HALF_UP));
            // 5. 网络
            long[] net = OshiMonitorUtil.getNetworkTraffic();
            metric.setNetIn(net[0]);
            metric.setNetOut(net[1]);
            // 6. 磁盘IO
            long[] diskIo = OshiMonitorUtil.getDiskIoSpeed();
            metric.setDiskReadSpeed(diskIo[0]);
            metric.setDiskWriteSpeed(diskIo[1]);

            // 上报服务端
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
}
