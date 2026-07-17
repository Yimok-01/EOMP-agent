package com.kinton.system.collect;


import com.kinton.system.client.DataReportClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.sshd.client.SshClient;
import org.apache.sshd.client.channel.ClientChannel;
import org.apache.sshd.client.channel.ClientChannelEvent;
import org.apache.sshd.client.session.ClientSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.io.ByteArrayOutputStream;
import java.util.Collections;
import java.util.List;
import java.util.Set;

/**
 * 端口监控 — 从服务端获取端口列表，SSH 检测端口存活并上报结果
 * <p>
 * 流程：获取端口列表 → 逐个检测 → 上报服务端
 */
@Slf4j
@Component
public class SshCheckTask {

    @Resource
    private DataReportClient dataReportClient;

    /** 待检测的目标机器 IP */
    @Value("${agent.host:127.0.0.1}")
    private String targetHost;

    /** SSH 连接参数（对应 application.yml ssh.* 配置） */
    @Value("${ssh.port:22}")
    private int sshPort;

    @Value("${ssh.user:}")
    private String sshUser;

    @Value("${ssh.password:}")
    private String sshPassword;

    public void execCommand() {
        String host = targetHost;

        log.info("【Agent】端口检测开始, host={}", host);

        // 1. 从服务端获取待检测端口列表（传IP，服务端根据IP查资产ID再查端口）
        List<Object> portList = dataReportClient.fetchPortList(host);
        if (portList == null || portList.isEmpty()) {
            log.info("【Agent】无待检测端口, host={}", host);
            return;
        }

        log.info("【Agent】获取到 {} 个待检测端口: {}", portList.size(), portList);

        // 2. 逐个检测端口
        if (sshUser.isEmpty()) {
            // 本机执行 netstat
            checkLocalPorts(host, portList);
        } else {
            // SSH 远程执行
            checkPortsViaSsh(host, portList);
        }
    }

    private void checkPortsViaSsh(String host, List<Object> portList) {
        try (SshClient sshClient = SshClient.setUpDefaultClient()) {
            sshClient.start();
            try (ClientSession session = sshClient.connect(sshUser, host, sshPort)
                    .verify(5000).getSession()) {
                session.addPasswordIdentity(sshPassword);
                session.auth().verify(5000);

                for (Object portObj : portList) {
                    Long port = portObj instanceof Number ? ((Number) portObj).longValue() : null;
                    if (port == null) continue;

                    String cmd = "netstat -ano | findstr LISTENING | findstr :" + port;
                    try (ClientChannel channel = session.createExecChannel(cmd)) {
                        ByteArrayOutputStream out = new ByteArrayOutputStream();
                        channel.setOut(out);
                        channel.open().verify(5000);
                        Set<ClientChannelEvent> events = channel.waitFor(
                                Collections.singleton(ClientChannelEvent.CLOSED), 10000);

                        if (events.contains(ClientChannelEvent.TIMEOUT)) {
                            log.warn("【Agent】端口 {} 检测超时", port);
                            reportPortResult(host, port, 1, "检测超时");
                            continue;
                        }

                        String output = out.toString();
                        boolean isListening = output != null && !output.trim().isEmpty();
                        if (isListening) {
                            log.info("【Agent】端口 {} 存活", port);
                            reportPortResult(host, port, 0, "端口存活");
                        } else {
                            log.warn("【Agent】端口 {} 未存活", port);
                            reportPortResult(host, port, 1, "端口未存活");
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.error("【Agent】SSH端口检测异常", e);
            reportPortResult(host, 0L, 1, "SSH连接失败: " + e.getMessage());
        }
    }

    private void checkLocalPorts(String host, List<Object> portList) {
        try {
            // 先获取所有 LISTENING 端口（必须通过 cmd.exe 执行管道，否则 | 不会被解释）
            Process process = Runtime.getRuntime().exec(
                    new String[]{"cmd.exe", "/c", "netstat -ano | findstr LISTENING"});
            java.io.BufferedReader reader = new java.io.BufferedReader(
                    new java.io.InputStreamReader(process.getInputStream()));
            StringBuilder netstatOutput = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                netstatOutput.append(line).append("\n");
            }
            process.waitFor();

            String allPorts = netstatOutput.toString();

            // 对每个待检测端口判断是否在 netstat 输出中
            for (Object portObj : portList) {
                Long port = portObj instanceof Number ? ((Number) portObj).longValue() : null;
                if (port == null) continue;

                boolean isListening = allPorts.contains(":" + port);
                if (isListening) {
                    log.debug("【Agent】本机端口 {} 存活", port);
                    reportPortResult(host, port, 0, "端口存活");
                } else {
                    log.warn("【Agent】本机端口 {} 未存活", port);
                    reportPortResult(host, port, 1, "端口未存活");
                }
            }
        } catch (Exception e) {
            log.error("【Agent】本机端口检测异常", e);
            reportPortResult(host, 0L, 1, "本机执行netstat失败: " + e.getMessage());
        }
    }

    private void reportPortResult(String ip, Long port, int status, String message) {
        PortCheckResultDTO result = new PortCheckResultDTO();
        result.setIp(ip);
        result.setPort(port);
        result.setStatus(status);
        result.setMessage(message);
        dataReportClient.reportPortCheckResult(result);
    }
}
