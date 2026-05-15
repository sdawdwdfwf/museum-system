package com.mu.service;

import com.mybatisflex.core.service.IService;
import com.mu.pojo.entity.Permission;

import java.util.List;

public interface PermissionService extends IService<Permission> {

    List<String> getPermCodes(Long userId);
}
