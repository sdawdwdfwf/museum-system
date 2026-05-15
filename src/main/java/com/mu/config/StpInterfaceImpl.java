package com.mu.config;

import cn.dev33.satoken.stp.StpInterface;
import com.mu.service.RolePermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class StpInterfaceImpl implements StpInterface {

    private final RolePermissionService rolePermissionService;

    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        return rolePermissionService.getRoleCodes(Long.valueOf(loginId.toString()));
    }

    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        return rolePermissionService.getPermCodes(Long.valueOf(loginId.toString()));
    }
}
