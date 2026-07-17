package com.kinton.system.service;


import com.kinton.common.core.domain.entity.assetInfo;
import com.kinton.system.domain.*;
import com.kinton.system.job.domain.JobExecution;

/**
 * 告警统一派发服务 — 各告警源调用此接口将告警写入统一消息台账
 *
 * @author kinton
 */
public interface AlarmDispatchService {

    /**
     * 派发指标告警
     */
    SysAlarmMessage dispatchMetricAlarm(MetricAlarm source, assetInfo asset);

    /**
     * 派发 JVM 告警
     */
    SysAlarmMessage dispatchJvmAlarm(JvmAlarm source, assetInfo asset);

    /**
     * 派发文件监控告警
     */
    SysAlarmMessage dispatchFileAlarm(FileMonitorResult source, assetInfo asset);

    /**
     * 派发作业执行失败告警
     */
    SysAlarmMessage dispatchJobFailure(JobExecution execution, String errorDetail);

    /**
     * 派发系统同步失败告警
     */
    SysAlarmMessage dispatchSystemSyncFailure(String sourceName, String errorDetail, String suggestedAction);
}
