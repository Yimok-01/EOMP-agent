package com.kinton.system.controller;

import com.kinton.system.domain.AjaxResult;
import com.kinton.system.domain.ServerMetric;
import com.kinton.system.service.ServerMetricService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 服务器监控指标 REST API
 * <p>
 * 接收其他主机采集的服务器指标数据（CPU、内存、磁盘、网络、负载等）
 * 并写入本机数据库，实现跨主机数据汇聚。
 * </p>
 *
 * @author kinton
 */
@Slf4j
@RestController
@RequestMapping("/api/metrics")
public class ServerMetricController {

    @Resource
    private ServerMetricService serverMetricService;

    /**
     * 接收单条服务器指标数据
     */
    @PostMapping("/server")
    public AjaxResult receiveServerMetric(@Valid @RequestBody ServerMetric metric) {
        log.info("【API接收】服务器指标数据: ip={}, cpu={}%, mem={}%",
                metric.getIp(), metric.getCpuUsage(), metric.getMemUsage());
        metric.setCreateTime(LocalDateTime.now());
        if (metric.getCollectTime() == null) {
            metric.setCollectTime(LocalDateTime.now());
        }
        serverMetricService.save(metric);
        return AjaxResult.success("指标数据接收成功", metric.getId());
    }

    /**
     * 批量接收服务器指标数据
     */
    @PostMapping("/server/batch")
    public AjaxResult receiveServerMetricBatch(@Valid @RequestBody List<ServerMetric> metrics) {
        log.info("【API接收】批量服务器指标数据: {} 条", metrics.size());
        for (ServerMetric metric : metrics) {
            metric.setCreateTime(LocalDateTime.now());
            if (metric.getCollectTime() == null) {
                metric.setCollectTime(LocalDateTime.now());
            }
        }
        serverMetricService.saveBatch(metrics);
        return AjaxResult.success("批量指标数据接收成功，共" + metrics.size() + "条");
    }
}
