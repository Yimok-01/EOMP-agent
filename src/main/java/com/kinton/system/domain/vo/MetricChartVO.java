package com.kinton.system.domain.vo;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class MetricChartVO {
    private String time;          // 时间（小时/天/周）
    private BigDecimal cpuUsage;   // CPU使用率
    private BigDecimal memUsage;   // 内存使用率
    private BigDecimal diskUsage;  // 磁盘使用率
}
