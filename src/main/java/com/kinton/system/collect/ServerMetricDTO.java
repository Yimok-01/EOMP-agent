package com.kinton.system.collect;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 服务器指标 DTO（上报用，与服务端 ServerMetric 字段一致）
 */
@Data
public class ServerMetricDTO {
    private Long assetId;
    private String ip;
    private String hostname;
    private BigDecimal cpuUsage;
    private BigDecimal memUsage;
    private BigDecimal diskUsage;
    private Long netIn;
    private Long netOut;
    private BigDecimal load1;
    private BigDecimal load5;
    private BigDecimal load15;
    private Long diskReadSpeed;
    private Long diskWriteSpeed;
    private LocalDateTime collectTime;
}
