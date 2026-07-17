package com.kinton.system.job.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 作业执行主机结果
 */
@Data
@TableName("job_execution_host")
public class JobExecutionHost {

    @TableId
    private Long hostId;

    private Long execId;

    private Long assetId;

    private String ipAddress;

    private String hostname;

    private String envTag;

    private String businessLine;

    private String execStatus;

    private Integer exitCode;

    private String outputLog;

    private String errorLog;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private Long durationMs;

    private Integer retryCount;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}