package com.kinton.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.kinton.system.domain.AssetAccount;

/**
 * 资产账户 Service 接口
 */
public interface IAssetAccountService extends IService<AssetAccount> {

    /**
     * 获取资产默认账户
     */
    AssetAccount getDefaultAccount(Long assetId);

    /**
     * 设为默认账户（会先取消该资产其他默认账户）
     */
    void setDefaultAccount(Long id);

    /**
     * 取消指定资产的所有默认标记
     */
    void clearDefaultFlag(Long assetId);
}