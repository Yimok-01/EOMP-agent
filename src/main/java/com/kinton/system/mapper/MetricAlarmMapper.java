package com.kinton.system.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.kinton.system.domain.MetricAlarm;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface MetricAlarmMapper extends BaseMapper<MetricAlarm> {
}