package com.kinton.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Mapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.kinton.system.domain.SysAlarmMessage;
import org.apache.ibatis.annotations.Param;

/**
 * 告警消息 Mapper
 */
@Mapper
public interface SysAlarmMessageMapper extends BaseMapper<SysAlarmMessage> {

    /**
     * 分页查询告警消息（含已读状态）
     */
    IPage<SysAlarmMessage> selectPageWithReadStatus(Page<SysAlarmMessage> page,
                                                     @Param("query") SysAlarmMessage query,
                                                     @Param("userId") Long userId);

    /**
     * 查询未读消息数
     */
    long selectUnreadCount(@Param("userId") Long userId);

    /**
     * 软删除（归档）
     */
    int archiveByIds(@Param("ids") Long[] messageIds);

    /**
     * 根据ID查询并更新已读
     */
    SysAlarmMessage selectByIdWithReadMark(@Param("messageId") Long messageId,
                                           @Param("userId") Long userId);
}