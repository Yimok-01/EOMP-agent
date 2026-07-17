package com.kinton.system.service.impl;

import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.kinton.system.domain.ServerMetric;
import com.kinton.system.domain.dto.ServerMetricDTO;
import com.kinton.system.domain.vo.MetricChartVO;
import com.kinton.system.mapper.ServerMetricMapper;
import com.kinton.system.service.ServerMetricService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class ServerMetricServiceImpl extends ServiceImpl<ServerMetricMapper, ServerMetric> implements ServerMetricService {

}
