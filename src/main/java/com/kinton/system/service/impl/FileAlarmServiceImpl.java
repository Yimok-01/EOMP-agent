package com.kinton.system.service.impl;

import com.kinton.common.core.domain.entity.assetInfo;
import com.kinton.system.domain.FileMonitorResult;

import com.kinton.system.service.AlarmDispatchService;
import com.kinton.system.service.AssetInfoService;
import com.kinton.system.service.FileAlarmService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Slf4j
@Service
public class FileAlarmServiceImpl implements FileAlarmService {
    @Resource
   private RedisTemplate redisTemplate;
    @Resource
    private AssetInfoService assetInfoService;
    @Resource
    private AlarmDispatchService alarmDispatchService;
    @Override
    public void sendFileMonitorAlarm(FileMonitorResult result) {
        String key = "file_monitor_alarm:"+result.getRuleId();
        redisTemplate.opsForValue().set(key,result);
        // 派发到统一消息台账
        try {
            assetInfo asset = assetInfoService.getById(result.getAssetId());
            if (asset != null) {
                alarmDispatchService.dispatchFileAlarm(result, asset);
            }
        } catch (Exception e) {
            log.error("【文件告警派发失败】assetId={}, ruleId={}, msg={}", result.getAssetId(), result.getRuleId(), result.getMessage(), e);
        }
    }
}
