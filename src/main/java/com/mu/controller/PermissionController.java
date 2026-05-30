package com.mu.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.stp.StpUtil;
import com.mu.annotation.Log;
import com.mu.pojo.dto.Result;
import com.mu.pojo.dto.UpdateRolePermReq;
import com.mu.pojo.entity.Permission;
import com.mu.service.PermissionService;
import com.mu.service.RoleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** 权限接口 */
@RestController
@RequestMapping("/permissions")
@RequiredArgsConstructor
public class PermissionController {

    private final PermissionService permissionService;
    private final RoleService roleService;

    /** 获取当前用户所有权限码 */
    @SaCheckLogin
    @GetMapping
    public Result<List<String>> currentPermissions() {
        long userId = StpUtil.getLoginIdAsLong();
        return Result.ok(permissionService.getPermCodes(userId));
    }

    /** 列出所有权限 */
    @SaCheckPermission("perm:list")
    @GetMapping("/list")
    public Result<List<Permission>> list() {
        return Result.ok(permissionService.list());
    }

    /** 修改对应角色权限 */
    @Log(type = "security", operation = "修改角色权限", target = "权限管理")
    @SaCheckPermission("role:update-perms")
    @PutMapping("/role_perms")
    public Result<Void> updateRolePermissions(@Valid @RequestBody UpdateRolePermReq req) {
        roleService.updateRolePermissions(req.getRoleId(), req.getPermIds());
        return Result.ok();
    }
}
