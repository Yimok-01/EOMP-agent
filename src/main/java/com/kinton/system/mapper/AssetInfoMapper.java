package com.kinton.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.kinton.common.core.domain.entity.assetInfo;
import com.kinton.system.common.core.domain.entity.typeDistributionVo;
import com.kinton.system.common.core.domain.entity.envDistributionVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface AssetInfoMapper extends BaseMapper<assetInfo> {

    List<assetInfo> selectPageConfigList(Page<assetInfo> page, @Param("assetInfo") assetInfo assetInfo);

    List<typeDistributionVo> selectAssetInfoByStatus();

    List<envDistributionVO> selectAssetInfoByEnv();
}
