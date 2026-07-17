package com.kinton.system.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.kinton.system.domain.SysAlarmMessage;
import org.springframework.stereotype.Service;

/**
 * 告警消息 Service 接口
 *
 * @author kinton
 */
@Service
public interface IAlarmMessageService extends IService<SysAlarmMessage> {

    /**
     * 分页查询告警消息（自动按当前用户作用域过滤+携带已读状态）
     */
    IPage<SysAlarmMessage> selectPageWithReadStatus(Page<SysAlarmMessage> page, SysAlarmMessage query);

    /**
     * 查询当前用户未读消息数
     */
    long selectUnreadCount();

    /**
     * 归档（软删除）
     */
    boolean archiveByIds(Long[] messageIds);

    /**
     * 根据ID查询并自动标记已读
     */
    SysAlarmMessage selectByIdWithReadMark(Long messageId, Long userId);
}
