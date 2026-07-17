package com.kinton.system.job.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.kinton.system.job.domain.JobExecution;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface JobExecutionMapper extends BaseMapper<JobExecution> {
}