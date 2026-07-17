package com.kinton.system.domain;

import lombok.Data;
import java.io.Serializable;

/**
 * 监控告警统一实体（HTTP探活/端口监控/JVM监控共用）
 */
@Data
public class AlarmMessage implements Serializable {
    // 唯一ID
    private String alarmId;
    // 类型：http/port/jvm
    private String type;
    // 服务名
    private String service;
    // 服务器IP
    private String ip;
    // 端口（port类型专用）
    // 告警内容
    private String message;
    // 级别：WARN/ERROR
    private String level;
    // 时间戳（毫秒）
    private Long timestamp;
    private String BusinessLine;
}