package com.kinton.system.collect;


import com.kinton.system.client.DataReportClient;
import com.kinton.system.config.AgentProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * HTTP 接口探活 — 检查服务端健康接口并上报结果
 * <p>
 * 原服务端 XXL-Job handler: httpHealthCheckJob
 * 迁移后：检测 → DataReportClient.post → 服务端
 * <p>
 * URL 从配置类 AgentProperties 中获取 host + httpCheckDefaultPort 拼接
 */
@Slf4j
@Component
public class HttpHealthCheckTask {

    @Resource
    private DataReportClient dataReportClient;

    @Resource
    private AgentProperties agentProperties;

    @Value("${server.port}")
    private int serverPort;

    public void checkHealth() {
        log.info("【Agent】HTTP 健康检测开始");

        // 从配置类获取 host，端口直接从 server.port 取
        String checkUrl = "http://" + agentProperties.getHost() + ":" + serverPort + "/actuator/health";
        List<String> checkUrls = java.util.Collections.singletonList(checkUrl);

        for (String url : checkUrls) {
            HttpHealthResultDTO result = new HttpHealthResultDTO();
            result.setUrl(url);
            long start = System.currentTimeMillis();

            try {
                org.springframework.web.client.RestTemplate restTemplate =
                        new org.springframework.web.client.RestTemplate();

                org.springframework.http.ResponseEntity<String> response =
                        restTemplate.getForEntity(url, String.class);

                result.setResponseTimeMs(System.currentTimeMillis() - start);
                result.setHttpStatus(response.getStatusCodeValue());

                if (response.getStatusCode().is2xxSuccessful()
                        && response.getBody() != null
                        && response.getBody().contains("UP")) {
                    result.setStatus(0); // 健康
                    result.setMessage("服务正常");
                } else {
                    result.setStatus(1); // 异常
                    result.setMessage("响应异常: HTTP " + response.getStatusCodeValue()
                            + ", body=" + response.getBody());
                }
            } catch (Exception e) {
                result.setResponseTimeMs(System.currentTimeMillis() - start);
                result.setStatus(1);
                result.setMessage("连接失败: " + e.getMessage());
            }

            result.setIp(extractHost(url));
            dataReportClient.reportHttpHealthResult(result);
            log.info("【Agent】HTTP 检测结果: url={}, status={}, msg={}",
                    url, result.getStatus(), result.getMessage());
        }

        log.info("【Agent】HTTP 健康检测完成");
    }

    private String extractHost(String url) {
        try {
            return new java.net.URL(url).getHost();
        } catch (Exception e) {
            return url;
        }
    }
}
