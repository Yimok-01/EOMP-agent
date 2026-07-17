package com.kinton.system.collect;

import lombok.Data;

/**
 * HTTP 健康检测结果 DTO（上报用）
 */
@Data
public class HttpHealthResultDTO {
    private String ip;
    private String url;
    /** 0=健康 1=异常 */
    private Integer status;
    private Integer httpStatus;
    private String responseBody;
    private String message;
    private Long responseTimeMs;
}
