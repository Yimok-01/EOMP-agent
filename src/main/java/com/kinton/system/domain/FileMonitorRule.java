package com.kinton.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("file_monitor_rule")
public class FileMonitorRule {
    @TableId(value = "id")
    private Long id;
    @TableField(value = "asset_id")
    private Long assetId;
    @TableField(value = "rule_name")
    private String ruleName;
    @TableField(value = "monitor_path")
    private String monitorPath;
    @TableField(value = "expected_count")
    private Integer expectedCount;
    @TableField(value = "min_size_kb")
    private Long minSizeKb;
    @TableField(value = "max_size_kb")
    private Long maxSizeKb;
    @TableField(value = "valid_hours")
    private Integer validHours;
    @TableField(value = "expected_md5")
    private String expectedMd5;
    @TableField(value = "enable")
    private Integer enable;
    @TableField(value = "create_time")
    private LocalDateTime createTime;
    private String filePattern;
    private String handleRemark;
}
