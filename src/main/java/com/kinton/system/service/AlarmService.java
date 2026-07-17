package com.kinton.system.service;

import com.kinton.system.domain.FileMonitorResult;
import org.springframework.stereotype.Service;

@Service
public interface AlarmService {
    void sendFileMonitorAlarm(FileMonitorResult result);
}
