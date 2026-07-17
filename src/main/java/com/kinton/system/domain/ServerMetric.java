package com.kinton.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
@Data
@TableName("server_metric")
public class ServerMetric {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    @TableField(value = "asset_id")
    private Long assetId;
    @TableField(value = "ip_address")
    private String ip;
    @TableField(value = "cpu_usage")
    private BigDecimal cpuUsage;
    @TableField(value = "mem_usage")
    private BigDecimal memUsage;
    @TableField(value = "disk_usage")
    private BigDecimal diskUsage;
    @TableField(value = "net_in")
    private Long netIn;
    @TableField(value = "net_out")
    private Long netOut;
    @TableField(value = "load1")
    private BigDecimal load1;
    @TableField(value = "load5")
    private BigDecimal load5;
    @TableField(value = "load15")
    private BigDecimal load15;
    @TableField(value = "collect_time")
    private LocalDateTime collectTime;
    @TableField(value = "create_time")
    private LocalDateTime createTime;
    String hostname;
    private Long diskReadSpeed;
    private Long diskWriteSpeed;
    @TableField(exist = false)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime begin;
    @TableField(exist = false)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime end;

}
