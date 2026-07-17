package com.kinton.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.kinton.system.domain.MetricAlarm;
import com.kinton.system.mapper.MetricAlarmMapper;
import com.kinton.system.service.MetricAlarmService;
import org.springframework.stereotype.Service;

@Service
public class AlarmServiceImpl extends ServiceImpl<MetricAlarmMapper, MetricAlarm> implements MetricAlarmService {
}
