package com.kinton.system.controller;

import com.kinton.system.domain.AjaxResult;
import com.kinton.system.domain.FileMonitorResult;
import com.kinton.system.service.FileMonitorResultService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * 文件监控结果 REST API
 * <p>
 * 接收其他主机的文件监控检测结果，并写入本机数据库。
 * </p>
 *
 * @author kinton
 */
@Slf4j
@RestController
@RequestMapping("/api/file-monitor")
public class FileMonitorResultController {

    @Resource
    private FileMonitorResultService fileMonitorResultService;

    /**
     * 接收单条文件监控结果
     */
    @PostMapping("/result")
    public AjaxResult receiveFileMonitorResult(@Valid @RequestBody FileMonitorResult result) {
        log.info("【API接收】文件监控结果: ruleId={}, assetId={}, status={}",
                result.getRuleId(), result.getAssetId(), result.getStatus());
        fileMonitorResultService.save(result);
        return AjaxResult.success("文件监控结果接收成功", result.getId());
    }

    /**
     * 批量接收文件监控结果
     */
    @PostMapping("/result/batch")
    public AjaxResult receiveFileMonitorResultBatch(@Valid @RequestBody List<FileMonitorResult> results) {
        log.info("【API接收】批量文件监控结果: {} 条", results.size());
        fileMonitorResultService.saveBatch(results);
        return AjaxResult.success("批量文件监控结果接收成功，共" + results.size() + "条");
    }
}
