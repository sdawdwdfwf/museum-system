package com.mu.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.mu.annotation.Log;
import com.mu.config.BackupScheduler;
import com.mu.pojo.dto.CronReq;
import com.mu.pojo.dto.PageQuery;
import com.mu.pojo.dto.PageResult;
import com.mu.pojo.dto.Result;
import com.mu.pojo.entity.BackupRecord;
import com.mu.service.BackupService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.scheduling.support.CronExpression;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/** 数据库备份接口 */
@RestController
@RequestMapping("/backups")
@RequiredArgsConstructor
public class BackupController {

    private final BackupService backupService;
    private final BackupScheduler backupScheduler;

    /** 开启数据库备份 */
    @Log(operation = "数据库备份", target = "数据管理")
    @SaCheckPermission("backup:manage")
    @PostMapping
    public Result<BackupRecord> backup() {
        return Result.ok(backupService.backup());
    }

    /** 备份记录列表 */
    @SaCheckPermission("backup:manage")
    @GetMapping
    public Result<PageResult<BackupRecord>> list(@Valid PageQuery req) {
        return Result.ok(backupService.page(req));
    }

    /** 查询定时备份cron */
    @SaCheckPermission("backup:manage")
    @GetMapping("/cron")
    public Result<String> getCron() {
        return Result.ok(backupScheduler.getCron());
    }

    /** 修改定时备份cron */
    @Log(operation = "修改备份定时", target = "数据管理")
    @SaCheckPermission("backup:manage")
    @PutMapping("/cron")
    public Result<Void> updateCron(@Valid @RequestBody CronReq req) {
        try {
            CronExpression.parse(req.getCron());
        } catch (Exception e) {
            throw new RuntimeException("cron表达式格式错误: " + e.getMessage());
        }
        backupScheduler.updateCron(req.getCron());
        return Result.ok();
    }

    /** 从备份恢复数据库 */
    @Log(operation = "数据库恢复", target = "数据管理")
    @SaCheckPermission("backup:manage")
    @PostMapping("/{id}/restore")
    public Result<Void> restore(@PathVariable Long id) {
        backupService.restore(id);
        return Result.ok();
    }

    /** 下载备份文件 */
    @SaCheckPermission("backup:manage")
    @GetMapping("/{id}/download")
    public void download(@PathVariable Long id, HttpServletResponse response) throws IOException {
        File file = backupService.getFile(id);
        response.setContentType("application/octet-stream");
        response.setHeader("Content-Disposition", "attachment; filename=" +
                URLEncoder.encode(file.getName(), StandardCharsets.UTF_8));
        response.setContentLengthLong(file.length());
        Files.copy(file.toPath(), response.getOutputStream());
    }
}
