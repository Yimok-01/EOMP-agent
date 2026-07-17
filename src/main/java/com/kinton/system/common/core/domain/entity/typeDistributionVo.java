package com.kinton.system.common.core.domain.entity;

/**
 * 资产类型分布 VO
 */
public class typeDistributionVo {
    private String assetType;
    private Long count;

    public String getAssetType() {
        return assetType;
    }

    public void setAssetType(String assetType) {
        this.assetType = assetType;
    }

    public Long getCount() {
        return count;
    }

    public void setCount(Long count) {
        this.count = count;
    }
}