package com.kinton.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("jvm_alarm")
public class JvmAlarm implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private String metricName;

    private BigDecimal currentValue;

    private BigDecimal thresholdValue;

    private String alertLevel;

    private String message;

    private Integer status;

    private LocalDateTime createTime;

    private LocalDateTime handleTime;

    private String handleUser;
    private String hostIp;
}
