package com.kinton.system.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Agent 采集端配置
 */
@Data
@Component
@ConfigurationProperties(prefix = "agent")
public class AgentProperties {

    /** 服务端 API 基础地址 */
    private String serverUrl ;

    /** 采集端自身 host（上报指标时标记来源） */
    private String host;

    // ===================== 采集调度间隔配置（毫秒） =====================

    /** 全量采集总间隔（默认 5 分钟） */
    private long collectIntervalMs = 300_000L;

    /**
     * 各子任务可单独配置的间隔，不配置则跟随 collectIntervalMs
     */
    private Schedule schedule = new Schedule();

    @Data
    public static class Schedule {
        /** 系统指标采集间隔（毫秒），默认 5 分钟 */
        private long systemMetricsMs = 300_000L;

        /** JVM 指标采集间隔（毫秒），默认 5 分钟 */
        private long jvmMetricsMs = 300_000L;

        /** HTTP 探活检测间隔（毫秒），默认 5 分钟 */
        private long httpHealthMs = 300_000L;

        /** 端口检测间隔（毫秒），默认 5 分钟 */
        private long portCheckMs = 300_000L;

        /** 文件监控检测间隔（毫秒），默认 5 分钟 */
        private long fileMonitorMs = 300_000L;
    }
}
