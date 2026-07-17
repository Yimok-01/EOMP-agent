package com.kinton.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.kinton.system.domain.JvmMetric;
import com.kinton.system.mapper.JvmMetricMapper;
import com.kinton.system.service.JvmMetricService;
import org.springframework.stereotype.Service;

@Service
public class JvmMetricServiceImpl extends ServiceImpl<JvmMetricMapper, JvmMetric> implements JvmMetricService {
}
