package com.mu.service.impl;

import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import com.mu.mapper.RoleMapper;
import com.mu.mapper.RolePermissionMapper;
import com.mu.pojo.entity.Permission;
import com.mu.pojo.entity.Role;
import com.mu.pojo.entity.RolePermission;
import com.mu.pojo.entity.User;
import com.mu.service.RoleService;
import com.mu.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RoleServiceImpl extends ServiceImpl<RoleMapper, Role> implements RoleService {

    private final UserService userService;
    private final RolePermissionMapper rolePermissionMapper;

    @Override
    public List<String> getRoleCodes(Long userId) {
        User user = userService.getById(userId);
        if (user == null || user.getRoleId() == null) {
            return Collections.emptyList();
        }
        Role role = mapper.selectOneById(user.getRoleId());
        return role != null ? Collections.singletonList(role.getRoleCode()) : Collections.emptyList();
    }

    @Override
    @Transactional
    public void updateRolePermissions(Long roleId, List<Long> permIds) {
        Role role = mapper.selectOneWithRelationsById(roleId);
        Set<Long> currentIds = role != null && role.getPermissions() != null
                ? role.getPermissions().stream().map(Permission::getId).collect(Collectors.toSet())
                : Collections.emptySet();
        Set<Long> newIds = Set.copyOf(permIds);

        List<Long> toRemove = currentIds.stream()
                .filter(id -> !newIds.contains(id))
                .toList();
        List<Long> toAdd = newIds.stream()
                .filter(id -> !currentIds.contains(id))
                .toList();

        if (!toRemove.isEmpty()) {
            rolePermissionMapper.deleteByQuery(QueryWrapper.create()
                    .where("role_id = ?", roleId)
                    .and("permission_id IN (?)", toRemove));
        }
        if (!toAdd.isEmpty()) {
            List<RolePermission> entities = toAdd.stream()
                    .map(id -> new RolePermission().setRoleId(roleId).setPermissionId(id))
                    .toList();
            rolePermissionMapper.insertBatch(entities);
        }
    }
}
