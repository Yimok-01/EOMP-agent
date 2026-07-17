package com.kinton.system.controller;

import com.kinton.system.domain.AjaxResult;
import com.kinton.system.domain.JvmMetric;
import com.kinton.system.service.JvmMetricService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;

/**
 * JVM 监控指标 REST API
 * <p>
 * 接收其他主机采集的 JVM 指标数据（堆内存、GC、线程、类加载等）
 * 并写入本机数据库。
 * </p>
 *
 * @author kinton
 */
@Slf4j
@RestController
@RequestMapping("/api/metrics")
public class JvmMetricController {

    @Resource
    private JvmMetricService jvmMetricService;

    /**
     * 接收单条 JVM 指标数据
     */
    @PostMapping("/jvm")
    public AjaxResult receiveJvmMetric(@Valid @RequestBody JvmMetric metric) {
        log.info("【API接收】JVM指标数据: hostIp={}, heapUsed={}, heapMax={}",
                metric.getHostIp(), metric.getHeapUsed(), metric.getHeapMax());
        metric.setCreateTime(LocalDateTime.now());
        if (metric.getCollectTime() == null) {
            metric.setCollectTime(LocalDateTime.now());
        }
        jvmMetricService.save(metric);
        return AjaxResult.success("JVM指标数据接收成功", metric.getId());
    }

    /**
     * 批量接收 JVM 指标数据
     */
    @PostMapping("/jvm/batch")
    public AjaxResult receiveJvmMetricBatch(@Valid @RequestBody List<JvmMetric> metrics) {
        log.info("【API接收】批量JVM指标数据: {} 条", metrics.size());
        for (JvmMetric metric : metrics) {
            metric.setCreateTime(LocalDateTime.now());
            if (metric.getCollectTime() == null) {
                metric.setCollectTime(LocalDateTime.now());
            }
        }
        jvmMetricService.saveBatch(metrics);
        return AjaxResult.success("批量JVM指标数据接收成功，共" + metrics.size() + "条");
    }
}
