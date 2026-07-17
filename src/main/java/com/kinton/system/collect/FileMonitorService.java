package com.kinton.system.collect;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.kinton.system.client.DataReportClient;
import com.kinton.system.config.AgentProperties;
import com.kinton.system.config.SshProperties;
import com.kinton.system.util.SshFileUtil;
import com.kinton.system.util.VfsFileUtil;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

/**
 * 文件监控 — 对目标资产的文件进行存在性/数量/大小/时效性/MD5 校验并上报服务端
 * <p>
 * Agent 模式：从服务端 API 获取规则 → 执行校验 → 通过 API 上报结果
 */
@Slf4j
@Service
public class FileMonitorService {

    @Resource
    private DataReportClient dataReportClient;

    @Resource
    private AgentProperties agentProperties;

    @Resource
    private SshProperties sshProperties;

    public void checkAllRules() {
        String hostIp = agentProperties.getHost();
        log.info("【Agent】文件监控开始, host={}", hostIp);

        // 1. 从服务端获取该资产的文件监控规则
        List<Object> rules = dataReportClient.fetchFileMonitorRules(hostIp);
        if (rules.isEmpty()) {
            log.info("【Agent】无文件监控规则, 跳过");
            return;
        }

        // 2. 遍历规则执行校验
        for (Object ruleObj : rules) {
            JSONObject rule = (JSONObject) JSON.toJSON(ruleObj);
            Long ruleId = rule.getLong("id");
            String path = rule.getString("monitorPath");
            Integer expectedCount = rule.getInteger("expectedCount");
            Long minSizeKb = rule.getLong("minSizeKb");
            Long maxSizeKb = rule.getLong("maxSizeKb");
            Integer validHours = rule.getInteger("validHours");
            String expectedMd5 = rule.getString("expectedMd5");
            String sshHost = rule.getString("sshHost");
            int sshPort = rule.getIntValue("sshPort", 22);
            String sshUser = rule.getString("sshUser");
            String sshPwd = rule.getString("sshPassword");

            if (path == null) continue;

            // 规则未指定 SSH 信息时，回退到配置文件的默认 SSH 连接
            String targetHost = (sshHost != null && !sshHost.isEmpty()) ? sshHost : sshProperties.getHost();
            int targetPort = sshPort > 0 ? sshPort : sshProperties.getPort();
            String targetUser = (sshUser != null && !sshUser.isEmpty()) ? sshUser : sshProperties.getUser();
            String targetPwd = (sshPwd != null && !sshPwd.isEmpty()) ? sshPwd : sshProperties.getPassword();

            boolean isFtpOrSftp = path.trim().toLowerCase().startsWith("ftp://")
                    || path.trim().toLowerCase().startsWith("sftp://");

            if (isFtpOrSftp) {
                checkSingleRuleByVfs(ruleId, path, expectedCount, minSizeKb, maxSizeKb, validHours, expectedMd5);
            } else if (targetUser != null && !targetUser.isEmpty()) {
                if (!targetHost.equals(sshHost) || !targetPwd.equals(sshPwd)) {
                    log.info("【Agent】规则 {} 使用默认SSH连接: {}@{}:{}", ruleId, targetUser, targetHost, targetPort);
                }
                checkSingleRuleBySsh(ruleId, path, targetHost, targetPort, targetUser, targetPwd,
                        expectedCount, minSizeKb, maxSizeKb, validHours, expectedMd5);
            } else {
                log.warn("【Agent】规则 {} 缺少SSH连接信息且默认SSH未配置，跳过", ruleId);
            }
        }

        log.info("【Agent】文件监控完成");
    }

    // ===================== VFS 模式（FTP/SFTP） =====================

    private void checkSingleRuleByVfs(Long ruleId, String path,
                                       Integer expectedCount, Long minSizeKb, Long maxSizeKb,
                                       Integer validHours, String expectedMd5) {
        FileMonitorResultDTO result = new FileMonitorResultDTO();
        result.setRuleId(ruleId);
        result.setMonitorPath(path);
        result.setCheckTime(LocalDateTime.now());

        boolean hasError = false;
        try {
            // 存在性
            if (!VfsFileUtil.fileExists(path)) {
                result.setStatus("1");
                result.setCheckType("存在性");
                result.setMessage("未找到匹配规则的文件");
                dataReportClient.reportFileMonitorResult(result);
                return;
            }
            // 数量
            int count = VfsFileUtil.getFileTotalCount(path, null);
            if (expectedCount != null && count != expectedCount) {
                hasError = true;
                result.setStatus("1");
                result.setCheckType("数量");
                result.setMessage(String.format("预期%d个文件，实际%d个", expectedCount, count));
                dataReportClient.reportFileMonitorResult(result);
            }
            // 大小
            Long minSize = minSizeKb;
            Long maxSize = maxSizeKb;
            if (minSize != null && maxSize != null) {
                long size = VfsFileUtil.getFileSize(path);
                long sizeKb = size / 1024;
                if (sizeKb < minSize || sizeKb > maxSize) {
                    hasError = true;
                    result.setStatus("1");
                    result.setCheckType("大小");
                    result.setMessage(String.format("文件大小异常，当前%dKB，不在[%d,%d]区间", sizeKb, minSize, maxSize));
                    dataReportClient.reportFileMonitorResult(result);
                }
            }
            // 时效性
            if (validHours != null && validHours > 0) {
                long lastModified = VfsFileUtil.getFileLastModifiedTime(path);
                LocalDateTime mtime = LocalDateTime.ofInstant(
                        java.time.Instant.ofEpochMilli(lastModified), ZoneId.systemDefault());
                if (mtime.isBefore(LocalDateTime.now().minusHours(validHours))) {
                    hasError = true;
                    result.setStatus("1");
                    result.setCheckType("时效性");
                    result.setMessage("文件超过" + validHours + "小时未更新");
                    dataReportClient.reportFileMonitorResult(result);
                }
            }
            // MD5
            if (expectedMd5 != null && !expectedMd5.isEmpty()) {
                String md5 = VfsFileUtil.getFileMd5(path);
                if (!expectedMd5.equalsIgnoreCase(md5)) {
                    hasError = true;
                    result.setStatus("1");
                    result.setCheckType("MD5");
                    result.setMessage("文件MD5校验失败");
                    dataReportClient.reportFileMonitorResult(result);
                }
            }
            // 全部通过（仅当没有任何异常时才上报正常）
            if (!hasError) {
                result.setStatus("0");
                result.setMessage("校验正常");
                dataReportClient.reportFileMonitorResult(result);
            }

        } catch (Exception e) {
            log.error("【Agent】VFS文件校验异常, ruleId={}", ruleId, e);
            result.setStatus("1");
            result.setMessage("校验异常: " + e.getMessage());
            dataReportClient.reportFileMonitorResult(result);
        }
    }

    // ===================== SSH 模式（Windows/Linux 双平台） =====================

    private void checkSingleRuleBySsh(Long ruleId, String path,
                                       String host, int port, String user, String pwd,
                                       Integer expectedCount, Long minSizeKb, Long maxSizeKb,
                                       Integer validHours, String expectedMd5) {
        FileMonitorResultDTO result = new FileMonitorResultDTO();
        result.setRuleId(ruleId);
        result.setMonitorPath(path);
        result.setCheckTime(LocalDateTime.now());

        String osType = sshProperties.getOsType();
        boolean isWindows = "Windows".equalsIgnoreCase(osType);
        boolean hasError = false;

        try {
            // 1. 存在性
            boolean exists;
            if (isWindows) {
                String cmd = "powershell -Command \"(Get-ChildItem -Path '" + path + "' -File -ErrorAction SilentlyContinue | Measure-Object).Count -gt 0\"";
                String res = SshFileUtil.execCommand(host, port, user, pwd, cmd);
                exists = res.trim().equalsIgnoreCase("true") || res.trim().equals("1");
            } else {
                String cmd = "ls " + path + " 2>/dev/null | wc -l | awk '{print $1>0}'";
                String res = SshFileUtil.execCommand(host, port, user, pwd, cmd);
                exists = res.trim().equals("1");
            }
            if (!exists) {
                result.setStatus("1");
                result.setCheckType("存在性");
                result.setMessage("未找到匹配规则的文件");
                dataReportClient.reportFileMonitorResult(result);
                return;
            }

            // 2. 数量
            if (expectedCount != null) {
                int actualCount;
                if (isWindows) {
                    String cmd = "powershell -Command \"(Get-ChildItem -Path '" + path + "' -File -ErrorAction SilentlyContinue).Count\"";
                    String res = SshFileUtil.execCommand(host, port, user, pwd, cmd);
                    try { actualCount = Integer.parseInt(res.trim()); } catch (Exception e) { actualCount = 0; }
                } else {
                    String cmd = "ls " + path + " 2>/dev/null | wc -l";
                    String res = SshFileUtil.execCommand(host, port, user, pwd, cmd);
                    actualCount = Integer.parseInt(res.trim());
                }
                if (actualCount != expectedCount) {
                    hasError = true;
                    result.setStatus("1");
                    result.setCheckType("数量");
                    result.setMessage(String.format("预期%d个文件，实际%d个", expectedCount, actualCount));
                    dataReportClient.reportFileMonitorResult(result);
                }
            }

            // 3. 大小
            if (minSizeKb != null && maxSizeKb != null) {
                long sizeKb;
                if (isWindows) {
                    String cmd = "powershell -Command \"(Get-ChildItem -Path '" + path + "' -File -ErrorAction SilentlyContinue | Measure-Object -Property Length -Sum).Sum / 1KB\"";
                    String res = SshFileUtil.execCommand(host, port, user, pwd, cmd);
                    try { sizeKb = (long) Double.parseDouble(res.trim()); } catch (Exception e) { sizeKb = 0; }
                } else {
                    String cmd = "du -sb " + path + " 2>/dev/null | awk '{print $1/1024}'";
                    String res = SshFileUtil.execCommand(host, port, user, pwd, cmd);
                    sizeKb = (long) Double.parseDouble(res.trim());
                }
                if (sizeKb < minSizeKb || sizeKb > maxSizeKb) {
                    hasError = true;
                    result.setStatus("1");
                    result.setCheckType("大小");
                    result.setMessage(String.format("文件大小异常，当前%dKB，不在[%d,%d]区间", sizeKb, minSizeKb, maxSizeKb));
                    dataReportClient.reportFileMonitorResult(result);
                }
            }

            // 4. 时效性
            if (validHours != null && validHours > 0) {
                LocalDateTime mtime;
                if (isWindows) {
                    String cmd = "powershell -Command \"Get-ChildItem -Path '" + path + "' -File -ErrorAction SilentlyContinue | Sort-Object LastWriteTime -Descending | Select-Object -First 1 | ForEach-Object {$_.LastWriteTimeUtc.ToString('yyyy-MM-dd HH:mm:ss')}\"";
                    String timeStr = SshFileUtil.execCommand(host, port, user, pwd, cmd).trim();
                    if (timeStr.isEmpty()) mtime = LocalDateTime.now().minusYears(10);
                    else mtime = LocalDateTime.parse(timeStr.replace(" ", "T"));
                } else {
                    String cmd = "ls -t " + path + " 2>/dev/null | head -1 | xargs stat -c %y | cut -d '.' -f1";
                    String timeStr = SshFileUtil.execCommand(host, port, user, pwd, cmd).trim();
                    if (timeStr.isEmpty()) mtime = LocalDateTime.now().minusYears(10);
                    else mtime = LocalDateTime.parse(timeStr.replace(" ", "T"));
                }
                if (mtime.isBefore(LocalDateTime.now().minusHours(validHours))) {
                    hasError = true;
                    result.setStatus("1");
                    result.setCheckType("时效性");
                    result.setMessage("文件超过" + validHours + "小时未更新");
                    dataReportClient.reportFileMonitorResult(result);
                }
            }

            // 5. MD5
            if (expectedMd5 != null && !expectedMd5.isEmpty()) {
                String md5;
                if (isWindows) {
                    String cmd = "powershell -Command \"$f = Get-ChildItem -Path '" + path + "' -File -ErrorAction SilentlyContinue | Select-Object -First 1; " +
                            "if($f){(Get-FileHash -Path $f.FullName -Algorithm MD5).Hash}else{''}\"";
                    md5 = SshFileUtil.execCommand(host, port, user, pwd, cmd).trim().toUpperCase();
                } else {
                    String cmd = "ls " + path + " 2>/dev/null | head -1 | xargs md5sum 2>/dev/null | awk '{print $1}'";
                    md5 = SshFileUtil.execCommand(host, port, user, pwd, cmd).trim().toUpperCase();
                }
                if (!expectedMd5.equalsIgnoreCase(md5)) {
                    hasError = true;
                    result.setStatus("1");
                    result.setCheckType("MD5");
                    result.setMessage("文件格式异常、内容损坏、非标准业务文件");
                    dataReportClient.reportFileMonitorResult(result);
                }
            }

            // 全部通过（仅当没有任何异常时才上报正常）
            if (!hasError) {
                result.setStatus("0");
                result.setMessage("校验正常");
                dataReportClient.reportFileMonitorResult(result);
            }

        } catch (Exception e) {
            log.error("【Agent】SSH文件校验异常, ruleId={}", ruleId, e);
            result.setStatus("1");
            result.setMessage("校验异常: " + e.getMessage());
            dataReportClient.reportFileMonitorResult(result);
        }
    }
}