package com.mu.service;

import com.mybatisflex.core.service.IService;
import com.mu.pojo.entity.Role;

import java.util.List;

public interface RolePermissionService extends IService<Role> {

    List<String> getRoleCodes(Long userId);

    List<String> getPermCodes(Long userId);
}
