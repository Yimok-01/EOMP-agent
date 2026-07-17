package com.kinton.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.kinton.system.domain.FileMonitorResult;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface FileMonitorResultMapper extends BaseMapper<FileMonitorResult> {
    int fileErrorCount(@Param("assetIds") List<Long> assetIds);

    int fileMissingCount(@Param("assetIds") List<Long> assetIds);
}
