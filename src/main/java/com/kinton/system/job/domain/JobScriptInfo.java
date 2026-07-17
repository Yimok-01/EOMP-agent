package com.kinton.system.job.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 作业脚本信息
 */
@Data
@TableName("job_script_info")
public class JobScriptInfo {

    @TableId
    private Long scriptId;

    private String scriptName;

    private String scriptType;

    private String description;

    private Integer currentVersion;

    private String scriptContent;

    private String paramsDefine;

    private Integer timeoutSeconds;

    private String isHighRisk;

    private String riskCommands;

    private String auditStatus;

    private String status;

    private String delFlag;

    private String createBy;

    private LocalDateTime createTime;

    private String updateBy;

    private LocalDateTime updateTime;

    private String remark;
}