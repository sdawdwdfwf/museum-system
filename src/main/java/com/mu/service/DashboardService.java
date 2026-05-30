package com.mu.service;

import com.mu.pojo.vo.DashboardGrowthVo;
import com.mu.pojo.vo.DashboardRealTimeVo;

import java.time.LocalDate;
import java.util.Map;

public interface DashboardService {

    DashboardRealTimeVo realTime();

    Map<String, Map<String, Long>> visits();

    Map<String, DashboardGrowthVo> growth(LocalDate startDate);
}
