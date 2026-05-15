package com.mu.controller;

import com.mu.pojo.dto.LoginReq;
import com.mu.pojo.dto.RegisterReq;
import com.mu.pojo.dto.Result;
import com.mu.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/register")
    public Result<Void> register(@RequestBody RegisterReq req) {
        userService.register(req);
        return Result.ok();
    }

    @PostMapping("/login")
    public Result<String> login(@RequestBody LoginReq req) {
        return Result.ok(userService.login(req));
    }
}
