package com.kinton.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
@TableName("metric_threshold")
@Data
public class MetricThreshold {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String metricType;
    private Integer warn;
    private Integer critical;
    private Integer emergency;
    private Integer enable;
    @TableField(value = "Asset_id")
    private Integer AssetId;
}