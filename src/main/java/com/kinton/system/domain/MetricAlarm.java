package com.kinton.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("metric_alarm")
public class MetricAlarm {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long assetId;
    private String ip;
    private String metricType;
    private String alarmLevel;
    private String alarmContent;
    private Integer status;
    private LocalDateTime createTime;
}