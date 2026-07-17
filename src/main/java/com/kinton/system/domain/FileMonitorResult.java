package com.kinton.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("file_monitor_result")
public class FileMonitorResult implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long id;
    @TableField(value = "rule_id")
    private Long ruleId;
    @TableField(value = "asset_id")
    private Long assetId;
    @TableField(value = "monitor_path")
    private String monitorPath;
    @TableField(value = "check_time")
    private LocalDateTime checkTime;
    @TableField(value = "status")
    private Integer status;
    @TableField(value = "check_type")
    private String checkType;
    @TableField(value = "message")
    private String message;
    @TableField(value = "alarm_status")
    private Integer alarmStatus;
    @TableField(value = "handle_remark")
    private String handleRemark;


}
