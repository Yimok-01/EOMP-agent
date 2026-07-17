package com.kinton.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.kinton.system.domain.ServerMetric;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface MetrictMapper extends BaseMapper<ServerMetric> {
    List<ServerMetric> getList(ServerMetric serverMetric);
}
