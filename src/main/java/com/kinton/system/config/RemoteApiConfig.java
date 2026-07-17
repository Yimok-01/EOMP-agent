package com.kinton.system.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 远程 API 发送配置
 * <p>
 * 当配置了 remote-api.base-url 后，本地采集器会将数据通过 HTTP POST
 * 发送到远程 API 地址，而不是直接写入本机数据库。
 * 留空则保持默认行为（直接写入本机数据库）。
 * </p>
 *
 * <pre>
 * application.yml 配置示例:
 *   remote-api:
 *     # 远程 API 基础地址，例如 http://192.168.20.216:8085/api
 *     base-url: http://192.168.20.216:8085
 *     # 是否启用远程发送（默认 false）
 *     enabled: false
 * </pre>
 */
@Data
@Component
@ConfigurationProperties(prefix = "remote-api")
public class RemoteApiConfig {

    /** 远程 API 基础地址，为空则不启用远程发送 */
    private String baseUrl = "";

    /** 是否启用远程发送模式 */
    private boolean enabled = false;

    /** 连接超时（毫秒） */
    private int connectTimeout = 5000;

    /** 读取超时（毫秒） */
    private int readTimeout = 30000;

    /**
     * 判断是否已配置远程 API
     */
    public boolean isConfigured() {
        return enabled && baseUrl != null && !baseUrl.trim().isEmpty();
    }
}
