package com.kinton.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 告警消息主表 sys_alarm_message
 *
 * @author kinton
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_alarm_message")
public class SysAlarmMessage extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 消息ID */
    @TableId(type = IdType.AUTO)
    private Long messageId;

    /** 告警来源(metric/jvm/file_monitor/job_failure/system_sync) */
    private String alarmSource;

    /** 告警类型(cpu_usage/mem_usage/heap_usage/file_change/script_failure/sync_failure) */
    private String alarmType;

    /** 告警级别(CRITICAL/ERROR/WARN/INFO) */
    private String alarmLevel;

    /** 关联资产ID */
    private Long assetId;

    /** 资产IP */
    private String assetIp;

    /** 主机名 */
    private String assetHostname;

    /** 运维组 */
    private String operationGroup;

    /** 业务线 */
    private String businessLine;

    /** 告警标题 */
    private String templateTitle;

    /** 告警正文(标准化模板) */
    private String templateContent;

    /** 建议处理措施 */
    private String suggestedAction;

    /** 告警时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime alarmTime;

    /** 处理状态(0待处理 1处理中 2已处理) */
    private String status;

    /** 归档(0否 1是) */
    private String archiveFlag;

    // ===== 非数据库字段（用于前端展示） =====

    /** 是否已读 */
    @TableField(exist = false)
    @JsonProperty("isRead")
    private Boolean isRead;

    /** 阅读时间 */
    @TableField(exist = false)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime readTime;

    /** 告警时间-查询开始 */
    @TableField(exist = false)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime beginTime;

    /** 告警时间-查询结束 */
    @TableField(exist = false)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;
}
