package com.kinton.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.kinton.system.domain.FileMonitorResult;
import com.kinton.system.mapper.FileMonitorResultMapper;
import com.kinton.system.service.FileMonitorResultService;
import org.springframework.stereotype.Service;

@Service
public class FileMonitorResultServiceImpl extends ServiceImpl<FileMonitorResultMapper, FileMonitorResult> implements FileMonitorResultService {
}
