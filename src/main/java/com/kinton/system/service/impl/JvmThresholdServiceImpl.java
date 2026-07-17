package com.kinton.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.kinton.system.domain.JvmThreshold;
import com.kinton.system.mapper.JvmThresholdMapper;
import com.kinton.system.service.JvmThresholdService;
import org.springframework.stereotype.Service;

@Service
public class JvmThresholdServiceImpl extends ServiceImpl<JvmThresholdMapper, JvmThreshold> implements JvmThresholdService {
}
