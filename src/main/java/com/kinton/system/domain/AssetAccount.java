package com.kinton.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 资产账户实体
 */
@Data
@TableName("asset_account")
public class AssetAccount {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField(value = "asset_id")
    private Long assetId;

    @TableField(value = "account_name")
    private String accountName;

    @TableField(value = "account_type")
    private String accountType;

    @TableField(value = "account")
    private String account;

    @TableField(value = "password")
    private String password;

    @TableField(value = "is_default")
    private String isDefault;

    @TableField(value = "status")
    private String status;

    @TableField(value = "remark")
    private String remark;

    @TableField(value = "create_by")
    private String createBy;

    @TableField(value = "create_time")
    private LocalDateTime createTime;

    @TableField(value = "update_by")
    private String updateBy;

    @TableField(value = "update_time")
    private LocalDateTime updateTime;
}