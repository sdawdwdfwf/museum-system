package com.mu.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.mu.pojo.dto.OperationLogQueryReq;
import com.mu.pojo.dto.PageResult;
import com.mu.pojo.dto.Result;
import com.mu.pojo.entity.OperationLog;
import com.mu.service.OperationLogService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/** 日志接口 */
@RestController
@RequestMapping("/logs")
@RequiredArgsConstructor
public class OperationLogController {

    private final OperationLogService operationLogService;

    /** 查询日志记录 */
    @SaCheckPermission("log:list")
    @GetMapping
    public Result<PageResult<OperationLog>> list(@Valid @ModelAttribute OperationLogQueryReq req) {
        return Result.ok(operationLogService.page(req));
    }

    /** 导出日志 */
    @SaCheckPermission("log:export")
    @GetMapping("/export")
    public void export(@Valid @ModelAttribute OperationLogQueryReq req,
                       @RequestParam(defaultValue = "csv") String format,
                       HttpServletResponse response) throws IOException {
        byte[] data = operationLogService.export(req, format);
        String ext = "json".equalsIgnoreCase(format) ? "json" : "csv";
        response.setContentType("application/octet-stream");
        response.setHeader("Content-Disposition", "attachment; filename=" +
                URLEncoder.encode("logs." + ext, StandardCharsets.UTF_8));
        response.getOutputStream().write(data);
    }
}
