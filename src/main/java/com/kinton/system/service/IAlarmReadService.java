package com.kinton.system.service;

/**
 * 告警消息已读 Service 接口
 *
 * @author kinton
 */
public interface IAlarmReadService {

    /**
     * 标记单条消息已读
     */
    void markRead(Long messageId, Long userId);

    /**
     * 批量标记已读
     */
    void markReadBatch(Long userId, Long[] messageIds);

    /**
     * 标记当前用户所有可见消息为已读
     */
    void markAllRead(Long userId);

    /**
     * 查询用户对某消息是否已读
     */
    boolean hasRead(Long messageId, Long userId);
}
