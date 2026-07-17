package com.kinton.system.client;


import com.kinton.system.config.AgentProperties;
import com.kinton.system.domain.AjaxResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 数据上报客户端 — 将采集数据 HTTP POST 到服务端
 */
@Slf4j
@Component
public class   DataReportClient {

    private final RestTemplate restTemplate = new RestTemplate();

    @Resource
    private AgentProperties agentProperties;

    /**
     * 上报服务器指标
     */
    public boolean reportServerMetric(Object metric) {
        return post("/monitor/receive", metric);
    }

    /**
     * 上报 JVM 指标
     */
    public boolean reportJvmMetric(Object metric) {
        return post("/monitor/jvm/metrics/receive", metric);
    }

    /**
     * 上报文件监控结果
     */
    public boolean reportFileMonitorResult(Object result) {
        return post("/monitor/agent/file/result", result);
    }

    /**
     * 上报端口检测结果
     */
    public boolean reportPortCheckResult(Object result) {
        return post("/monitor/agent/port/result", result);
    }

    /**
     * 上报 HTTP 健康检测结果
     */
    public boolean reportHttpHealthResult(Object result) {
        return post("/monitor/agent/http/result", result);
    }

    /**
     * 上报账号连通性检测结果
     */
    public boolean reportAccountCheckResult(Object result) {
        return post("/monitor/agent/account/result", result);
    }

    /**
     * 获取文件监控规则列表
     * 服务端返回 AjaxResult 包装 { code, msg, data: [...] }，需从 data 字段提取列表
     */
    public List<Object> fetchFileMonitorRules(String assetIp) {
        try {
            String url = agentProperties.getServerUrl() + "/monitor/agent/file/rules?ip=" + assetIp;
            HttpHeaders headers = new HttpHeaders();
            headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
            HttpEntity<?> entity = new HttpEntity<>(headers);
            ResponseEntity<AjaxResult> response = restTemplate.exchange(
                    url, HttpMethod.GET, entity,
                    new ParameterizedTypeReference<AjaxResult>() {});
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                Object data = response.getBody().get(AjaxResult.DATA_TAG);
                if (data instanceof List<?>) {
                    return (List<Object>) data;
                }
            }
        } catch (Exception e) {
            log.error("获取文件监控规则失败 [ip={}]", assetIp, e);
        }
        return Collections.emptyList();
    }
    /**
     * 获取资产待检测的端口列表（根据IP查询）
     */
    public List<Object> fetchPortList(String ip) {
        try {
            String url = agentProperties.getServerUrl() + "/monitor/agent/port/list?ip=" + ip;
            HttpHeaders headers = new HttpHeaders();
            headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
            HttpEntity<?> entity = new HttpEntity<>(headers);
            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                    url, HttpMethod.GET, entity,
                    new ParameterizedTypeReference<Map<String, Object>>() {});
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                Object data = response.getBody().get("data");
                if (data instanceof List) {
                    return (List<Object>) data;
                }
            }
        } catch (Exception e) {
            log.error("获取端口列表失败 [ip={}]", ip, e);
        }
        return Collections.emptyList();
    }
    /**
     * 获取所有启用资产及其端口列表（全量扫描用）
     */
    public List<Map<String, Object>> fetchAllAssetPorts() {
        try {
            String url = agentProperties.getServerUrl() + "/monitor/agent/port/all";
            HttpHeaders headers = new HttpHeaders();
            headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
            HttpEntity<?> entity = new HttpEntity<>(headers);
            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                    url, HttpMethod.GET, entity,
                    new ParameterizedTypeReference<Map<String, Object>>() {});
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                Object data = response.getBody().get("data");
                if (data instanceof List) {
                    return (List<Map<String, Object>>) data;
                }
            }
        } catch (Exception e) {
            log.error("获取全资产端口列表失败", e);
        }
        return Collections.emptyList();
    }
    /**
     * 根据IP获取资产ID
     */
    public Long fetchAssetId(String ip) {
        try {
            String url = agentProperties.getServerUrl() + "/monitor/agent/asset/id?ip=" + ip;
            HttpHeaders headers = new HttpHeaders();
            headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
            HttpEntity<?> entity = new HttpEntity<>(headers);
            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                    url, HttpMethod.GET, entity,
                    new ParameterizedTypeReference<Map<String, Object>>() {});
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                Object data = response.getBody().get("data");
                if (data instanceof Number) {
                    return ((Number) data).longValue();
                }
            }
        } catch (Exception e) {
            log.error("获取资产ID失败 [ip={}]", ip, e);
        }
        return null;
    }

    /**
     * 通用 POST 上报
     */
    private boolean post(String path, Object body) {
        String url = agentProperties.getServerUrl() + path;
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Object> request = new HttpEntity<>(body, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);
            if (response.getStatusCode().is2xxSuccessful()) {
                log.debug("上报成功 [{}] — {}", path, response.getBody());
                return true;
            } else {
                log.warn("上报失败 [{}] — HTTP {}", path, response.getStatusCodeValue());
                return false;
            }
        } catch (Exception e) {
            log.error("上报异常 [{}] — {}", path, e.getMessage());
            return false;
        }
    }
}
