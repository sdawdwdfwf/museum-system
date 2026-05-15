package com.mu.service;

import com.mybatisflex.core.service.IService;
import com.mu.pojo.entity.Role;

import java.util.List;

public interface RoleService extends IService<Role> {

    List<String> getRoleCodes(Long userId);

    void updateRolePermissions(Long roleId, List<Long> permIds);
}
