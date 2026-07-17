package com.kinton.system.domain;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.util.Date;

/**
 * xxl_job_info 任务信息表 实体类
 */
@Data
@TableName("xxl_job_info")
public class XxlJobInfo {

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 执行器主键ID（关联 xxl_job_group）
     */
    @TableField("job_group")
    private Integer jobGroup;

    /**
     * 任务描述
     */
    @TableField("job_desc")
    private String jobDesc;

    /**
     * 添加时间
     */
    @TableField(value = "add_time", fill = FieldFill.INSERT)
    private Date addTime;

    /**
     * 更新时间
     */
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

    /**
     * 负责人
     */
    @TableField("author")
    private String author;

    /**
     * 报警邮件
     */
    @TableField("alarm_email")
    private String alarmEmail;

    /**
     * 调度类型：CRON/FIX_RATE/FIX_DELAY/NONE
     */
    @TableField("schedule_type")
    private String scheduleType;

    /**
     * 调度配置：cron 或固定频率值
     */
    @TableField("schedule_conf")
    private String scheduleConf;

    /**
     * 调度过期策略：DO_NOTHING/FIRE_ONCE/IGNORE
     */
    @TableField("misfire_strategy")
    private String misfireStrategy;

    /**
     * 执行器路由策略
     */
    @TableField("executor_route_strategy")
    private String executorRouteStrategy;

    /**
     * 执行器任务 handler（Bean名称）
     */
    @TableField("executor_handler")
    private String executorHandler;

    /**
     * 执行器任务参数
     */
    @TableField("executor_param")
    private String executorParam;

    /**
     * 阻塞处理策略：SERIAL_EXECUTION/DISCARD_LATER/COVER_EARLY
     */
    @TableField("executor_block_strategy")
    private String executorBlockStrategy;

    /**
     * 任务执行超时时间（秒）
     */
    @TableField("executor_timeout")
    private Integer executorTimeout;

    /**
     * 失败重试次数
     */
    @TableField("executor_fail_retry_count")
    private Integer executorFailRetryCount;

    /**
     * GLUE类型：BEAN/GLUE_SHELL/GLUE_PYTHON 等
     */
    @TableField("glue_type")
    private String glueType;

    /**
     * GLUE 源代码
     */
    @TableField("glue_source")
    private String glueSource;

    /**
     * GLUE 备注
     */
    @TableField("glue_remark")
    private String glueRemark;

    /**
     * GLUE 更新时间
     */
    @TableField("glue_updatetime")
    private Date glueUpdatetime;

    /**
     * 子任务ID（多个逗号分隔）
     */
    @TableField("child_jobid")
    private String childJobId;

    /**
     * 触发状态：1-运行中，0-停止
     */
    @TableField("trigger_status")
    private Integer triggerStatus;
}