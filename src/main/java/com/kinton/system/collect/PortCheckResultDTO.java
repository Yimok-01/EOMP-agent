package com.kinton.system.collect;

import lombok.Data;

/**
 * 端口检测结果 DTO（上报用）
 */
@Data
public class PortCheckResultDTO {
    private Long assetId;
    private String ip;
    private String hostname;
    private Long port;
    /** 0=存活 1=异常 */
    private Integer status;
    private String message;
    private String businessLine;
}
