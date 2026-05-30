package com.mu.controller;

import cn.dev33.satoken.annotation.SaCheckDisable;
import cn.dev33.satoken.annotation.SaCheckLogin;
import com.mu.annotation.Log;
import com.mu.pojo.dto.CommentQueryReq;
import com.mu.pojo.dto.CreateCommentReq;
import com.mu.pojo.dto.PageResult;
import com.mu.pojo.dto.Result;
import com.mu.pojo.vo.CommentVo;
import com.mu.service.UserCommentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 评论接口 */
@RestController
@RequestMapping("/comments")
@RequiredArgsConstructor
public class UserCommentController {

    private final UserCommentService userCommentService;

    /** 查询评论列表 */
    @GetMapping
    public Result<PageResult<CommentVo>> list(@Valid @ModelAttribute CommentQueryReq req) {
        return Result.ok(userCommentService.page(req));
    }

    /** 发表评论 */
    @Log(operation = "发表评论", target = "评论管理")
    @SaCheckLogin
    @SaCheckDisable("comment")
    @PostMapping
    public Result<Void> create(@Valid @RequestBody CreateCommentReq req) {
        userCommentService.create(req);
        return Result.ok();
    }

    /** 点赞/取消点赞评论 */
    @SaCheckLogin
    @PostMapping("/{id}/like")
    public Result<Void> like(@PathVariable Long id) {
        userCommentService.like(id);
        return Result.ok();
    }
}
