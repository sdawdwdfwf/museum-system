package com.mu.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.mu.pojo.dto.Result;
import com.mu.pojo.vo.DashboardGrowthVo;
import com.mu.pojo.vo.DashboardRealTimeVo;
import com.mu.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.Map;

/** 数据看板接口 */
@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    /** 实时数据统计 */
    @SaCheckPermission("dashboard:view")
    @GetMapping("/real-time")
    public Result<DashboardRealTimeVo> realTime() {
        return Result.ok(dashboardService.realTime());
    }

    /** 访问量统计 */
    @SaCheckPermission("dashboard:view")
    @GetMapping("/visits")
    public Result<Map<String, Map<String, Long>>> visits() {
        return Result.ok(dashboardService.visits());
    }

    /** 数据增长统计 */
    @SaCheckPermission("dashboard:view")
    @GetMapping("/growth")
    public Result<Map<String, DashboardGrowthVo>> growth(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate) {
        return Result.ok(dashboardService.growth(startDate));
    }
}
