package com.kinton.system.collect;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * JVM 指标 DTO（上报用，与服务端 JvmMetric 字段一致）
 */
@Data
public class JvmMetricDTO {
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
    private Integer classUnloaded;
    private BigDecimal gcRate;
    private String hostIp;
}
