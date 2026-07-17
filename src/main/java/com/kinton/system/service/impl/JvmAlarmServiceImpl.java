package com.kinton.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.kinton.system.domain.JvmAlarm;
import com.kinton.system.mapper.JvmAlarmMapper;
import com.kinton.system.service.JvmAlarmService;
import org.springframework.stereotype.Service;

@Service
public class JvmAlarmServiceImpl extends ServiceImpl<JvmAlarmMapper, JvmAlarm> implements JvmAlarmService {
}
