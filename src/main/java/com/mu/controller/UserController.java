package com.mu.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.mu.pojo.dto.LoginReq;
import com.mu.pojo.dto.RegisterReq;
import com.mu.pojo.dto.Result;
import com.mu.pojo.dto.UpdateProfileReq;
import com.mu.pojo.vo.UserInfoVo;
import com.mu.service.RolePermissionService;
import com.mu.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/** 用户接口 */
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final RolePermissionService rolePermissionService;
    private final HttpServletRequest request;

    /** 用户注册 */
    @PostMapping("/register")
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
            vo.setPermissions(rolePermissionService.getPermCodes(userId));
        }
        return Result.ok(vo);
    }

    /** 修改个人信息 */
    @PutMapping("/profile")
    public Result<Void> updateProfile(@Valid @RequestBody UpdateProfileReq req) {
        userService.updateProfile(req);
        return Result.ok();
    }
}
