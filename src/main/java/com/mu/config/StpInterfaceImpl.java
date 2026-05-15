package com.mu.config;

import cn.dev33.satoken.stp.StpInterface;
import com.mu.service.PermissionService;
import com.mu.service.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class StpInterfaceImpl implements StpInterface {

    private final RoleService roleService;
    private final PermissionService permissionService;

    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        return roleService.getRoleCodes(Long.valueOf(loginId.toString()));
    }

    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        return permissionService.getPermCodes(Long.valueOf(loginId.toString()));
    }
}
