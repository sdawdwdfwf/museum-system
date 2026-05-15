package com.mu.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import com.mu.pojo.dto.Result;
import com.mu.service.RolePermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** 权限接口 */
@RestController
@RequestMapping("/permissions")
@RequiredArgsConstructor
public class PermissionController {

    private final RolePermissionService rolePermissionService;

    /** 获取当前用户所有权限码 */
    @SaCheckLogin
    @GetMapping
    public Result<List<String>> currentPermissions() {
        long userId = StpUtil.getLoginIdAsLong();
        return Result.ok(rolePermissionService.getPermCodes(userId));
    }
}
