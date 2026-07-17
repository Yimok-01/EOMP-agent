package com.kinton.system.domain.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;


    @Data
    public class AssetDashboardVO {

        // 在线资产总数
        private Integer onlineTotal;

        // 离线资产总数
        private Integer offlineTotal;

        // 资产总数量
        private Integer total;

        // 各环境资产分布：key=环境名称，value=数量
        private Map<String, Integer> envDistribution;

        // 各分类资产统计：key=资产分类，value=数量
        private Map<String, Integer> typeDistribution;

        // 可选：各环境下在线离线明细（给图表用）
        private List<EnvAssetStatusDTO> envStatusList;
}
