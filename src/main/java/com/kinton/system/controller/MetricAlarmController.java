package com.kinton.system.controller;

import com.kinton.system.domain.AjaxResult;
import com.kinton.system.domain.MetricAlarm;
import com.kinton.system.service.MetricAlarmService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 指标告警 REST API
 * <p>
 * 接收其他主机触发的指标告警记录，并写入本机数据库。
 * </p>
 *
 * @author kinton
 */
@Slf4j
@RestController
@RequestMapping("/api/alarms")
public class MetricAlarmController {

    @Resource
    private MetricAlarmService metricAlarmService;

    /**
     * 接收单条指标告警
     */
    @PostMapping("/metric")
    public AjaxResult receiveMetricAlarm(@Valid @RequestBody MetricAlarm alarm) {
        log.info("【API接收】指标告警: assetId={}, type={}, level={}",
                alarm.getAssetId(), alarm.getMetricType(), alarm.getAlarmLevel());
        if (alarm.getCreateTime() == null) {
            alarm.setCreateTime(LocalDateTime.now());
        }
        metricAlarmService.save(alarm);
        return AjaxResult.success("指标告警接收成功", alarm.getId());
    }

    /**
     * 批量接收指标告警
     */
    @PostMapping("/metric/batch")
    public AjaxResult receiveMetricAlarmBatch(@Valid @RequestBody List<MetricAlarm> alarms) {
        log.info("【API接收】批量指标告警: {} 条", alarms.size());
        for (MetricAlarm alarm : alarms) {
            if (alarm.getCreateTime() == null) {
                alarm.setCreateTime(LocalDateTime.now());
            }
        }
        metricAlarmService.saveBatch(alarms);
        return AjaxResult.success("批量指标告警接收成功，共" + alarms.size() + "条");
    }
}
