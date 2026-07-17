package com.kinton.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.kinton.system.domain.SysAlarmMessage;
import com.kinton.system.mapper.SysAlarmMessageMapper;
import com.kinton.system.service.IAlarmMessageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;

/**
 * 告警消息 Service 实现
 */
@Slf4j
@Service
public class AlarmMessageServiceImpl extends ServiceImpl<SysAlarmMessageMapper, SysAlarmMessage>
        implements IAlarmMessageService {

    @Resource
    private SysAlarmMessageMapper alarmMessageMapper;

    @Override
    public IPage<SysAlarmMessage> selectPageWithReadStatus(Page<SysAlarmMessage> page, SysAlarmMessage query) {
        return alarmMessageMapper.selectPageWithReadStatus(page, query, null);
    }

    @Override
    public long selectUnreadCount() {
        return count(new LambdaQueryWrapper<SysAlarmMessage>()
                .eq(SysAlarmMessage::getArchiveFlag, "0"));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean archiveByIds(Long[] messageIds) {
        if (messageIds == null || messageIds.length == 0) {
            return false;
        }
        int rows = alarmMessageMapper.archiveByIds(messageIds);
        return rows > 0;
    }

    @Override
    public SysAlarmMessage selectByIdWithReadMark(Long messageId, Long userId) {
        return alarmMessageMapper.selectByIdWithReadMark(messageId, userId);
    }
}