package com.mu.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.mu.annotation.Log;
import com.mu.pojo.dto.BatchSensitiveWordReq;
import com.mu.pojo.dto.IdsReq;
import com.mu.pojo.dto.PageQuery;
import com.mu.pojo.dto.PageResult;
import com.mu.pojo.dto.Result;
import com.mu.pojo.entity.SensitiveWord;
import com.mu.service.SensitiveWordService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/** 敏感词接口 */
@RestController
@RequestMapping("/sensitive-words")
@RequiredArgsConstructor
public class SensitiveWordController {

    private final SensitiveWordService sensitiveWordService;

    /** 批量添加敏感词 */
    @Log(operation = "批量添加敏感词", target = "敏感词管理")
    @SaCheckPermission("sensitive-word:add")
    @PostMapping("/batch")
    public Result<Void> addBatch(@Valid @RequestBody BatchSensitiveWordReq req) {
        sensitiveWordService.addBatch(req.getWords(), req.getCategory());
        return Result.ok();
    }

    /** 分页列出敏感词 */
    @SaCheckPermission("sensitive-word:list")
    @GetMapping
    public Result<PageResult<SensitiveWord>> list(@Valid PageQuery req) {
        return Result.ok(sensitiveWordService.page(req));
    }

    /** 从文件批量导入敏感词 */
    @Log(operation = "导入敏感词", target = "敏感词管理")
    @SaCheckPermission("sensitive-word:import")
    @PostMapping("/import")
    public Result<Void> importFromFile(@RequestParam MultipartFile file,
                                       @RequestParam(required = false) String category) {
        sensitiveWordService.importFromFile(file, category);
        return Result.ok();
    }

    /** 批量删除敏感词 */
    @Log(operation = "批量删除敏感词", target = "敏感词管理")
    @SaCheckPermission("sensitive-word:delete")
    @DeleteMapping
    public Result<Void> deleteBatch(@Valid @RequestBody IdsReq req) {
        sensitiveWordService.removeByIds(req.getIds());
        return Result.ok();
    }
}
