package com.kinton.system.controller;

import com.kinton.system.domain.AjaxResult;
import com.kinton.system.domain.SysAlarmMessage;
import com.kinton.system.service.IAlarmMessageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

/**
 * 统一告警消息 REST API
 * <p>
 * 接收其他主机派发的统一告警消息，并写入本机数据库。
 * </p>
 *
 * @author kinton
 */
@Slf4j
@RestController
@RequestMapping("/api/alarms")
public class SysAlarmMessageController {

    @Resource
    private IAlarmMessageService alarmMessageService;

    /**
     * 接收单条统一告警消息
     */
    @PostMapping("/message")
    public AjaxResult receiveAlarmMessage(@Valid @RequestBody SysAlarmMessage message) {
        log.info("【API接收】统一告警消息: source={}, type={}, level={}",
                message.getAlarmSource(), message.getAlarmType(), message.getAlarmLevel());
        if (message.getAlarmTime() == null) {
            message.setAlarmTime(LocalDateTime.now());
        }
        if (message.getStatus() == null) {
            message.setStatus("0");
        }
        if (message.getArchiveFlag() == null) {
            message.setArchiveFlag("0");
        }
        message.setCreateBy("api");
        message.setCreateTime(new Date());
        alarmMessageService.save(message);
        return AjaxResult.success("告警消息接收成功", message.getMessageId());
    }

    /**
     * 批量接收统一告警消息
     */
    @PostMapping("/message/batch")
    public AjaxResult receiveAlarmMessageBatch(@Valid @RequestBody List<SysAlarmMessage> messages) {
        log.info("【API接收】批量统一告警消息: {} 条", messages.size());
        for (SysAlarmMessage message : messages) {
            if (message.getAlarmTime() == null) {
                message.setAlarmTime(LocalDateTime.now());
            }
            if (message.getStatus() == null) {
                message.setStatus("0");
            }
            if (message.getArchiveFlag() == null) {
                message.setArchiveFlag("0");
            }
            message.setCreateBy("api");
            message.setCreateTime(new Date());
        }
        alarmMessageService.saveBatch(messages);
        return AjaxResult.success("批量告警消息接收成功，共" + messages.size() + "条");
    }
}
