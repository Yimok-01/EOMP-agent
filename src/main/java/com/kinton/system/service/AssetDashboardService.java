package com.kinton.system.service;

import com.kinton.system.domain.dto.AssetDashboardVO;
import org.springframework.stereotype.Service;

@Service
public interface AssetDashboardService {
    AssetDashboardVO getDashboardStatistics();
}
