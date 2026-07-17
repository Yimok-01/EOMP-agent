package com.kinton.system.collect;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 文件监控结果 DTO（上报用）
 */
@Data
public class FileMonitorResultDTO {
    private Long ruleId;
    private Long assetId;
    private String ip;
    private String assetHostname;
    private String monitorPath;
    private LocalDateTime checkTime;
    /** 状态（0正常 1异常） */
    private String status;
    /** 检测类型 */
    private String checkType;
    /** 消息 */
    private String message;
    /** 告警状态（0未告警 1已告警） */
    private String alarmStatus;
}
