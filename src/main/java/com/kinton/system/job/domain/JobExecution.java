package com.kinton.system.job.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 作业执行计划实体
 */
@Data
@TableName("job_execution")
public class JobExecution implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 执行ID */
    @TableId(value = "exec_id", type = IdType.AUTO)
    private Long execId;

    /** 脚本ID */
    @TableField("script_id")
    private Long scriptId;

    /** 脚本名称 */
    @TableField("script_name")
    private String scriptName;

    /** 执行时的脚本版本 */
    @TableField("script_version")
    private Integer scriptVersion;

    /** 执行类型（0手动 1自动补算 2定时触发） */
    @TableField("exec_type")
    private String execType;

    /** 执行参数（JSON格式） */
    @TableField("exec_params")
    private String execParams;

    /** 目标主机总数 */
    @TableField("total_hosts")
    private Integer totalHosts;

    /** 成功主机数 */
    @TableField("success_hosts")
    private Integer successHosts;

    /** 失败主机数 */
    @TableField("failed_hosts")
    private Integer failedHosts;

    /** 执行状态（0待执行 1执行中 2成功 3部分成功 4失败 5取消） */
    @TableField("exec_status")
    private String execStatus;

    /** 开始时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("start_time")
    private LocalDateTime startTime;

    /** 结束时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("end_time")
    private LocalDateTime endTime;

    /** 总耗时（毫秒） */
    @TableField("duration_ms")
    private Long durationMs;

    /** 触发来源 */
    @TableField("trigger_source")
    private String triggerSource;

    /** 创建者 */
    @TableField("create_by")
    private String createBy;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("create_time")
    private LocalDateTime createTime;

    /** 更新者 */
    @TableField("update_by")
    private String updateBy;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("update_time")
    private LocalDateTime updateTime;

    /** 备注 */
    @TableField("remark")
    private String remark;
}