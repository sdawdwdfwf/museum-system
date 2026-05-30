package com.mu.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.mu.pojo.dto.CreateCommentReq;
import com.mu.pojo.dto.Result;
import com.mu.service.UserCommentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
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

    /** 发表评论 */
    @SaCheckLogin
    @PostMapping
    public Result<Void> create(@Valid @RequestBody CreateCommentReq req) {
        userCommentService.create(req);
        return Result.ok();
    }
}
