package com.mu.service.impl;

import com.mybatisflex.spring.service.impl.ServiceImpl;
import com.mu.mapper.RoleMapper;
import com.mu.pojo.entity.Role;
import com.mu.pojo.entity.User;
import com.mu.service.RoleService;
import com.mu.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RoleServiceImpl extends ServiceImpl<RoleMapper, Role> implements RoleService {

    private final UserService userService;

    @Override
    public List<String> getRoleCodes(Long userId) {
        User user = userService.getById(userId);
        if (user == null || user.getRoleId() == null) {
            return Collections.emptyList();
        }
        Role role = mapper.selectOneById(user.getRoleId());
        return role != null ? Collections.singletonList(role.getRoleCode()) : Collections.emptyList();
    }
}
