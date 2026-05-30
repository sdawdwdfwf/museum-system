package com.mu.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.stp.StpUtil;
import com.mu.pojo.dto.CreateAdminReq;
import com.mu.pojo.dto.LoginReq;
import com.mu.pojo.dto.PageResult;
import com.mu.pojo.dto.RegisterReq;
import com.mu.pojo.dto.UserQueryReq;
import com.mu.pojo.vo.UserInfoVo;
import com.mu.pojo.dto.Result;
import com.mu.pojo.dto.UpdateProfileReq;
import com.mu.pojo.dto.UserQueryReq;
import com.mu.pojo.entity.Role;
import com.mu.pojo.entity.User;
import com.mu.pojo.vo.UserInfoVo;
import com.mu.service.PermissionService;
import com.mu.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
// 445
/** 用户接口 */
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final PermissionService permissionService;
    private final HttpServletRequest request;

    /** 用户注册 */
    @PostMapping("/users/register")
    public Result<Void> register(@Valid @RequestBody RegisterReq req) {
        String source = request.getHeader("source");
        userService.register(req, source);
        return Result.ok();
    }

    /** 用户登录 */
    @PostMapping("/login")
    public Result<String> login(@Valid @RequestBody LoginReq req) {
        return Result.ok(userService.login(req));
    }

    /** 退出登录 */
    @PostMapping("/logout")
    public Result<Void> logout() {
        StpUtil.logout();
        return Result.ok();
    }

    /** 获取当前用户信息 */
    @GetMapping("/profile")
    public Result<UserInfoVo> info() {
        long userId = StpUtil.getLoginIdAsLong();
        UserInfoVo vo = userService.getOneAs(userService.queryChain().where("id = ?", userId), UserInfoVo.class);
        if (vo != null && "system".equals(vo.getRegisterSource())) {
            vo.setPermissions(permissionService.getPermCodes(userId));
        }
        return Result.ok(vo);
    }

    /** 修改个人信息 */
    @PutMapping("/profile")
    public Result<Void> updateProfile(@Valid @RequestBody UpdateProfileReq req) {
        userService.updateProfile(req);
        return Result.ok();
    }

    /** 创建管理员 */
    @SaCheckRole("super_admin")
    @PostMapping("/admin")
    public Result<Void> createAdmin(@Valid @RequestBody CreateAdminReq req) {
        userService.createAdmin(req);
        return Result.ok();
    }

    /** 启用/禁用管理员 */
    @SaCheckRole("super_admin")
    @PutMapping("/{id}/status")
    public Result<Void> toggleStatus(@PathVariable Long id) {
        User user = userService.getById(id);
        if(user == null) {
            throw new RuntimeException("用户员不存在");
        }
        if(user.getRoleId().equals(Role.SUPER_ADMIN)){
            throw new RuntimeException("禁止禁用超级管理员");
        }
        Integer newStatus = user.getStatus() != null && user.getStatus().equals(User.ENABLE)
                ? User.DISABLE : User.ENABLE;
        userService.updateById(new User().setId(id).setStatus(newStatus));
        return Result.ok();
    }

    /** 查询用户列表 */
    @SaCheckRole("super_admin")
    @GetMapping("/list")
    public Result<PageResult<UserInfoVo>> list(@Valid @ModelAttribute UserQueryReq req) {
        return Result.ok(userService.page(req));
    }
}
