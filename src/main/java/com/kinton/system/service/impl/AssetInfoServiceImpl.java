package com.kinton.system.service.impl;


import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.kinton.common.core.domain.entity.assetInfo;
import com.kinton.system.mapper.AssetInfoMapper;
import com.kinton.system.service.AssetInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class AssetInfoServiceImpl extends ServiceImpl<AssetInfoMapper, assetInfo> implements AssetInfoService {

}