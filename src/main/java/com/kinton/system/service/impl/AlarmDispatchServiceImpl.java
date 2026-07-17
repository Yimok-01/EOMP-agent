package com.kinton.system.service.impl;

import com.kinton.common.core.domain.entity.assetInfo;
import com.kinton.system.domain.*;
import com.kinton.system.job.domain.JobExecution;

import com.kinton.system.service.AlarmDispatchService;
import com.kinton.system.service.IAlarmMessageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;

/**
 * 告警统一派发服务实现 — 构建标准化模板并写入统一消息台账
 *
 * @author kinton
 */
@Slf4j
@Service
public class AlarmDispatchServiceImpl implements AlarmDispatchService {

    @Resource
    private IAlarmMessageService alarmMessageService;

    private static final DateTimeFormatter DTF = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    @Transactional
    public SysAlarmMessage dispatchMetricAlarm(MetricAlarm source, assetInfo asset) {
        String level = normalizeLevel(source.getAlarmLevel());
        String type = source.getMetricType();
        String hostname = asset != null ? asset.getHostname() : "-";

        String title = String.format("[%s] 指标告警 - %s - %s", level, hostname, type);
        String timeStr = source.getCreateTime() != null ? source.getCreateTime().format(DTF) : "-";
        String ip = asset != null ? asset.getIpAddress() : source.getIp();
        String content = buildTemplate(timeStr, ip, hostname, "指标异常 - " + type,
                source.getAlarmContent(), level);
        String action = buildSuggestedAction(level);

        SysAlarmMessage msg = createBaseMessage(level, title, content, action,
                source.getCreateTime() != null ? source.getCreateTime() : LocalDateTime.now());
        msg.setAlarmSource("metric");
        msg.setAlarmType(type);
        msg.setAssetId(asset != null ? asset.getId() : source.getAssetId());
        msg.setAssetIp(ip);
        msg.setAssetHostname(hostname);
        if (asset != null) {
            msg.setOperationGroup(asset.getOperationGroup());
            msg.setBusinessLine(asset.getBusinessLine());
        }

        alarmMessageService.save(msg);
        log.warn("【告警派发】指标告警 messageId={} asset={}", msg.getMessageId(), ip);
        return msg;
    }

    @Override
    @Transactional
    public SysAlarmMessage dispatchJvmAlarm(JvmAlarm source, assetInfo asset) {
        String level = normalizeLevel(source.getAlertLevel());
        String hostname = asset != null ? asset.getHostname() : "-";

        String title = String.format("[%s] JVM告警 - %s - %s", level, hostname, source.getMetricName());
        String timeStr = source.getCreateTime() != null ? source.getCreateTime().format(DTF) : "-";
        String ip = source.getHostIp() != null ? source.getHostIp() :
                    (asset != null ? asset.getIpAddress() : "-");
        String content = buildTemplate(timeStr, ip, hostname,
                "JVM指标异常 - " + source.getMetricName(),
                source.getMessage(), level);
        String action = "建议：检查JVM堆内存配置和GC频率，必要时重启应用。";

        SysAlarmMessage msg = createBaseMessage(level, title, content, action,
                source.getCreateTime() != null ? source.getCreateTime() : LocalDateTime.now());
        msg.setAlarmSource("jvm");
        msg.setAlarmType(source.getMetricName());
        msg.setAssetIp(ip);
        msg.setAssetHostname(hostname);
        if (asset != null) {
            msg.setAssetId(asset.getId());
            msg.setOperationGroup(asset.getOperationGroup());
            msg.setBusinessLine(asset.getBusinessLine());
        }

        alarmMessageService.save(msg);
        log.warn("【告警派发】JVM告警 messageId={} asset={}", msg.getMessageId(), ip);
        return msg;
    }

    @Override
    @Transactional
    public SysAlarmMessage dispatchFileAlarm(FileMonitorResult source, assetInfo asset) {
        String hostname = asset != null ? asset.getHostname() : "-";
        String ip = asset != null ? asset.getIpAddress() : "-";

        String title = String.format("[WARN] 文件监控告警 - %s - %s", hostname, source.getCheckType());
        String timeStr = source.getCheckTime() != null ? source.getCheckTime().format(DTF) : "-";
        String content = buildTemplate(timeStr, ip, hostname,
                "文件异常 - " + source.getCheckType(),
                source.getMessage() != null ? source.getMessage() : "-",
                "WARN");
        String action = "建议：检查文件生成链路和业务系统状态。";

        SysAlarmMessage msg = createBaseMessage("WARN", title, content, action,
                source.getCheckTime() != null ? source.getCheckTime() : LocalDateTime.now());
        msg.setAlarmSource("file_monitor");
        msg.setAlarmType(source.getCheckType() != null ? "file_" + source.getCheckType() : "file_change");
        msg.setAssetId(source.getAssetId());
        msg.setAssetIp(ip);
        msg.setAssetHostname(hostname);
        if (asset != null) {
            msg.setOperationGroup(asset.getOperationGroup());
            msg.setBusinessLine(asset.getBusinessLine());
        }

        alarmMessageService.save(msg);
        log.warn("【告警派发】文件告警 messageId={} asset={}", msg.getMessageId(), ip);
        return msg;
    }

    @Override
    @Transactional
    public SysAlarmMessage dispatchJobFailure(JobExecution execution, String errorDetail) {
        String scriptName = execution != null ? execution.getScriptName() : "-";
        String title = String.format("[ERROR] 作业执行失败 - %s", scriptName);
        String now = LocalDateTime.now().format(DTF);
        String detail = errorDetail != null ? errorDetail : "-";
        String content = buildTemplate(now, "-", "-", "作业执行异常 - " + scriptName,
                detail, "ERROR");
        String action = "建议：检查脚本日志和服务状态后重新执行。";

        SysAlarmMessage msg = createBaseMessage("ERROR", title, content, action, LocalDateTime.now());
        msg.setAlarmSource("job_failure");
        msg.setAlarmType("script_failure");
        msg.setAlarmTime(execution != null && execution.getEndTime() != null
                ? execution.getEndTime() : LocalDateTime.now());
        msg.setRemark("execId=" + (execution != null ? execution.getExecId() : ""));

        alarmMessageService.save(msg);
        log.warn("【告警派发】作业失败告警 messageId={} script={}", msg.getMessageId(), scriptName);
        return msg;
    }

    @Override
    @Transactional
    public SysAlarmMessage dispatchSystemSyncFailure(String sourceName, String errorDetail,
                                                     String suggestedAction) {
        String title = String.format("[ERROR] 系统同步失败 - %s", sourceName);
        String now = LocalDateTime.now().format(DTF);
        String content = buildTemplate(now, "-", "-", "系统同步异常 - " + sourceName,
                errorDetail != null ? errorDetail : "-", "ERROR");
        String action = suggestedAction != null ? suggestedAction : "建议：检查网络连接和认证信息后重试同步。";

        SysAlarmMessage msg = createBaseMessage("ERROR", title, content, action, LocalDateTime.now());
        msg.setAlarmSource("system_sync");
        msg.setAlarmType("sync_failure");

        alarmMessageService.save(msg);
        log.warn("【告警派发】同步失败告警 messageId={} source={}", msg.getMessageId(), sourceName);
        return msg;
    }

    // ===================== 私有方法 =====================

    private SysAlarmMessage createBaseMessage(String level, String title, String content,
                                               String action, LocalDateTime alarmTime) {
        SysAlarmMessage msg = new SysAlarmMessage();
        msg.setAlarmLevel(level);
        msg.setAlarmTime(alarmTime);
        msg.setTemplateTitle(title);
        msg.setTemplateContent(content);
        msg.setSuggestedAction(action);
        msg.setStatus("0");
        msg.setArchiveFlag("0");
        msg.setCreateBy("system");
        msg.setCreateTime(new Date());
        return msg;
    }

    /**
     * 标准化告警模板
     */
    private String buildTemplate(String alarmTime, String ip, String hostname,
                                  String type, String detail, String level) {
        return String.format(
                "【告警时间】 %s\n【资产IP】 %s\n【主机名】 %s\n【异常类型】 %s\n【异常详情】 %s\n【告警级别】 %s",
                alarmTime, ip, hostname, type, detail, level);
    }

    private String buildSuggestedAction(String level) {
        switch (level) {
            case "CRITICAL":
                return "紧急：立即排查，必要时重启服务或扩容。";
            case "ERROR":
                return "严重：检查最近变更，联系运维处理。";
            case "WARN":
                return "关注：观察趋势，在运维窗口处理。";
            default:
                return "请根据告警详情排查处理。";
        }
    }

    private String normalizeLevel(String level) {
        if (level == null) return "WARN";
        switch (level) {
            case "紧急":   return "CRITICAL";
            case "严重":   return "ERROR";
            case "一般":   return "WARN";
            default:       return level.toUpperCase();
        }
    }
}
