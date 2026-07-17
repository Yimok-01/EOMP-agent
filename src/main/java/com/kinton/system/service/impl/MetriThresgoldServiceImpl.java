package com.kinton.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.kinton.system.domain.MetricThreshold;
import com.kinton.system.mapper.MetricThresholdMapper;
import com.kinton.system.service.MetricThresholdService;
import org.springframework.stereotype.Service;

@Service
public class MetriThresgoldServiceImpl extends ServiceImpl<MetricThresholdMapper, MetricThreshold>  implements MetricThresholdService {
}
