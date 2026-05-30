package com.mu.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.mu.annotation.Log;
import com.mu.pojo.dto.ContentReviewQueryReq;
import com.mu.pojo.dto.PageResult;
import com.mu.pojo.dto.Result;
import com.mu.pojo.dto.ReviewBatchReq;
import com.mu.pojo.dto.ReviewStatsQueryReq;
import com.mu.pojo.entity.ContentReview;
import com.mu.pojo.vo.ReviewStatsVo;
import com.mu.service.ContentReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 审核接口 */
@RestController
@RequestMapping("/reviews")
@RequiredArgsConstructor
public class ContentReviewController {

    private final ContentReviewService contentReviewService;

    /** 分页查询审核列表 */
    @SaCheckPermission("review:list")
    @GetMapping
    public Result<PageResult<ContentReview>> list(@Valid ContentReviewQueryReq req) {
        return Result.ok(contentReviewService.page(req));
    }

    /** 审核统计 */
    @SaCheckPermission("review:stats")
    @GetMapping("/stats")
    public Result<ReviewStatsVo> stats(@Valid ReviewStatsQueryReq req) {
        return Result.ok(contentReviewService.stats(req));
    }

    /** 批量通过审核 */
    @Log(operation = "批量通过审核", target = "内容审核")
    @SaCheckPermission("review:approve")
    @PutMapping("/approve")
    public Result<Void> approveBatch(@Valid @RequestBody ReviewBatchReq req) {
        contentReviewService.approveBatch(req.getIds());
        return Result.ok();
    }

    /** 批量拒绝审核 */
    @Log(operation = "批量拒绝审核", target = "内容审核")
    @SaCheckPermission("review:reject")
    @PutMapping("/reject")
    public Result<Void> rejectBatch(@Valid @RequestBody ReviewBatchReq req) {
        if (req.getReason() == null || req.getReason().isBlank()) {
            throw new RuntimeException("拒绝原因不能为空");
        }
        contentReviewService.rejectBatch(req.getIds(), req.getReason());
        return Result.ok();
    }
}
