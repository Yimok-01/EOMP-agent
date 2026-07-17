package com.kinton.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.kinton.system.domain.AjaxResult;
import com.kinton.system.domain.FileMonitorRule;
import com.kinton.system.mapper.FileMonitorRuleMapper;
import com.kinton.system.service.FileMonitorRuleService;

import com.kinton.system.util.XxlJobCronUtil;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
public class FileMonitorRuleServiceImpl extends ServiceImpl<FileMonitorRuleMapper, FileMonitorRule> implements FileMonitorRuleService {
    @Resource
    private XxlJobCronUtil xxlJobCronUtil;
    @Override
    public AjaxResult Save(FileMonitorRule rule) {
        Long count = this.lambdaQuery()
                .eq(FileMonitorRule::getEnable, 1)
                .eq(FileMonitorRule::getAssetId, rule.getAssetId())  // 按资产ID判断重复
                .eq(FileMonitorRule::getMonitorPath, rule.getMonitorPath()) // 按路径判断重复（更合理）
                .count();
        if (rule.getEnable() == 1 && count > 0) {
            return AjaxResult.error("当前资产已存在并启用了 " + rule.getMonitorPath() + " 文件规则");
        }
        // 保存规则
       save(rule);
        return AjaxResult.success();
    }

    @Override
    public AjaxResult UpdateById(FileMonitorRule rule) {
        FileMonitorRule byId = getById(rule.getId());
        Long count = this.lambdaQuery()
            .eq(FileMonitorRule::getEnable, 1)
            .eq(FileMonitorRule::getAssetId, rule.getAssetId())  // 按资产ID判断重复
            .eq(FileMonitorRule::getMonitorPath, rule.getMonitorPath()) // 按路径判断重复（更合理）
            .count();
        if (rule.getEnable() == 1 && count > 0) {
            return AjaxResult.error("当前路径规则已存在并启用了 " + rule.getMonitorPath() + " 文件规则",byId);
        }
        updateById(rule);
        return AjaxResult.success(byId);

    }
}
