package com.kinton.system.controller;

import com.kinton.system.domain.AjaxResult;
import com.kinton.system.domain.JvmAlarm;
import com.kinton.system.service.JvmAlarmService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;

/**
 * JVM 告警 REST API
 * <p>
 * 接收其他主机触发的 JVM 告警记录，并写入本机数据库。
 * </p>
 *
 * @author kinton
 */
@Slf4j
@RestController
@RequestMapping("/api/alarms")
public class JvmAlarmController {

    @Resource
    private JvmAlarmService jvmAlarmService;

    /**
     * 接收单条 JVM 告警
     */
    @PostMapping("/jvm")
    public AjaxResult receiveJvmAlarm(@Valid @RequestBody JvmAlarm alarm) {
        log.info("【API接收】JVM告警: hostIp={}, metric={}, level={}",
                alarm.getHostIp(), alarm.getMetricName(), alarm.getAlertLevel());
        if (alarm.getCreateTime() == null) {
            alarm.setCreateTime(LocalDateTime.now());
        }
        jvmAlarmService.save(alarm);
        return AjaxResult.success("JVM告警接收成功", alarm.getId());
    }

    /**
     * 批量接收 JVM 告警
     */
    @PostMapping("/jvm/batch")
    public AjaxResult receiveJvmAlarmBatch(@Valid @RequestBody List<JvmAlarm> alarms) {
        log.info("【API接收】批量JVM告警: {} 条", alarms.size());
        for (JvmAlarm alarm : alarms) {
            if (alarm.getCreateTime() == null) {
                alarm.setCreateTime(LocalDateTime.now());
            }
        }
        jvmAlarmService.saveBatch(alarms);
        return AjaxResult.success("批量JVM告警接收成功，共" + alarms.size() + "条");
    }
}
