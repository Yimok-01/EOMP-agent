package com.kinton.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("jvm_threshold")
public class JvmThreshold implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private String metricName;

    private BigDecimal thresholdValue;

    private String operator;

    private String alertLevel;

    private Integer enabled;

    private String description;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
    private Long assetId;
}
