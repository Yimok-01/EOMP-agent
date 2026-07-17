package com.kinton.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("jvm_metric")
public class JvmMetric implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private LocalDateTime collectTime;

    private Long heapUsed;

    private Long heapMax;

    private Long nonHeapUsed;

    private Long gcYoungCount;

    private Long gcYoungTime;

    private Long gcOldCount;

    private Long gcOldTime;

    private Integer threadCount;

    private Integer threadPeak;

    private Integer classLoaded;

    private Integer classUnloaded = 0;

    private LocalDateTime createTime;
   @TableField(value = "gc_rate")
    private BigDecimal gcRate;
   @TableField(value = "host_ip")
    private String hostIp;
}
