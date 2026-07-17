package com.kinton.system.common.core.domain.entity;

/**
 * 环境分布 VO
 */
public class envDistributionVO {
    private String envTag;
    private Long count;

    public String getEnvTag() {
        return envTag;
    }

    public void setEnvTag(String envTag) {
        this.envTag = envTag;
    }

    public Long getCount() {
        return count;
    }

    public void setCount(Long count) {
        this.count = count;
    }
}