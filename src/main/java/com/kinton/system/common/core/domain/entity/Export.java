package com.kinton.system.common.core.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 导出记录
 */
@Data
@TableName("sys_export_log")
public class Export {
    private Long id;
    private Long exportCount;
    private String exportUser;
    private LocalDateTime exportTime;
}