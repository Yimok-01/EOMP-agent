package com.kinton.system.common.core.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 资产信息实体 (common)
 */
@Data
@TableName("asset_info")
public class assetInfo {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField(value = "ip_address")
    private String ipAddress;

    @TableField(value = "hostname")
    private String hostname;

    @TableField(value = "idc_room")
    private String idcRoom;

    @TableField(value = "env_tag")
    private String envTag;

    @TableField(value = "business_line")
    private String businessLine;

    @TableField(value = "responsible_person")
    private String responsiblePerson;

    @TableField(value = "jumpserver_asset_id")
    private String jumpserverAssetId;

    @TableField(value = "asset_platform")
    private String platform;

    @TableField(value = "os_version")
    private String osVersion;

    @TableField(value = "cpu_info")
    private String cpuInfo;

    @TableField(value = "memory_info")
    private String memoryInfo;

    @TableField(value = "disk_capacity")
    private String diskCapacity;

    @TableField(value = "asset_type")
    private Integer assetType;

    @TableField(value = "asset_status")
    private Integer assetStatus;

    @TableField(value = "operation_group")
    private String operationGroup;

    @TableField(value = "sync_status")
    private Integer syncStatus;

    @TableField(value = "sync_retry_count")
    private Integer syncRetryCount;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime archiveTime;

    private String protocol;
    private Integer port;
}