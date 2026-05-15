package com.mu.service.impl;

import com.mu.mapper.PermissionMapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import com.mu.mapper.RoleMapper;
import com.mu.pojo.entity.Permission;
import com.mu.pojo.entity.Role;
import com.mu.pojo.entity.User;
import com.mu.service.RolePermissionService;
import com.mu.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class RolePermissionServiceImpl extends ServiceImpl<RoleMapper, Role> implements RolePermissionService {

    private final UserService userService;
    private final PermissionMapper permissionMapper;

    @Override
    @Cacheable(value = "default", key = "'role:' + #userId")
    public List<String> getRoleCodes(Long userId) {
        User user = userService.getById(userId);
        if (user == null || user.getRoleId() == null) {
            return Collections.emptyList();
        }
        Role role = mapper.selectOneById(user.getRoleId());
        return role != null ? Collections.singletonList(role.getRoleCode()) : Collections.emptyList();
    }

    @Override
    @Cacheable(value = "default", key = "'perm:' + #userId")
    public List<String> getPermCodes(Long userId) {
        User user = userService.getById(userId);
        if (user == null || user.getRoleId() == null) {
            return Collections.emptyList();
        }
        Role role = mapper.selectOneWithRelationsById(user.getRoleId());
        if (role == null || role.getPermissions() == null) {
            return Collections.emptyList();
        }
        if (role.getId().equals(Role.SUPER_ADMIN)) {
            return Objects.requireNonNull(permissionMapper.selectAll())
                    .stream()
                    .map(Permission::getPermCode)
                    .toList();
        }
        return role.getPermissions().stream()
                .map(Permission::getPermCode)
                .toList();
    }
}
