package com.kinton.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.kinton.system.domain.AjaxResult;
import com.kinton.system.domain.FileMonitorRule;
import org.springframework.stereotype.Service;

@Service
public interface FileMonitorRuleService extends IService<FileMonitorRule> {
    AjaxResult Save(FileMonitorRule rule);

    AjaxResult UpdateById(FileMonitorRule rule);
}
