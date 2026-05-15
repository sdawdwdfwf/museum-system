package com.mu.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.mu.pojo.dto.LoginReq;
import com.mu.pojo.dto.RegisterReq;
import com.mu.pojo.dto.Result;
import com.mu.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 用户接口 */
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final HttpServletRequest request;

    /** 用户注册 */
    @PostMapping("/register")
    public Result<Void> register(@RequestBody RegisterReq req) {
        String source = request.getHeader("source");
        userService.register(req, source);
        return Result.ok();
    }

    /** 用户登录 */
    @PostMapping("/login")
    public Result<String> login(@RequestBody LoginReq req) {
        return Result.ok(userService.login(req));
    }

    /** 退出登录 */
    @PostMapping("/logout")
    public Result<Void> logout() {
        StpUtil.logout();
        return Result.ok();
    }
}
