package com.kinton.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.kinton.system.domain.ServerMetric;
import com.kinton.system.domain.vo.MetricChartVO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ServerMetricMapper extends BaseMapper<ServerMetric> {
    List<MetricChartVO> getByHour(Long assetId);

    List<MetricChartVO> getByDay(Long assetId);

    List<MetricChartVO> getByWeek(Long assetId);
}
