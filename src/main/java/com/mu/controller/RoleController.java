package com.mu.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.mu.annotation.Log;
import com.mu.pojo.dto.CreateRoleReq;
import com.mu.pojo.dto.Result;
import com.mu.pojo.entity.Role;
import com.mu.service.RoleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** 角色接口 */
@RestController
@RequestMapping("/roles")
@RequiredArgsConstructor
public class RoleController {

    private final RoleService roleService;

    /** 列出所有角色 */
    @SaCheckPermission("role:list")
    @GetMapping("/list")
    public Result<List<Role>> list() {
        return Result.ok(roleService.list());
    }

    /** 创建角色 */
    @Log(type = "security", operation = "创建角色", target = "角色管理")
    @SaCheckPermission("role:create")
    @PostMapping
    public Result<Void> create(@Valid @RequestBody CreateRoleReq req) {
        Role role = new Role()
                .setRoleCode(req.getRoleCode())
                .setRoleName(req.getRoleName())
                .setDescription(req.getDescription())
                .setStatus(Role.ENABLE);
        roleService.save(role);
        return Result.ok();
    }

    /** 删除角色 */
    @Log(type = "security", operation = "删除角色", target = "角色管理")
    @SaCheckPermission("role:delete")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        roleService.removeById(id);
        return Result.ok();
    }
}
