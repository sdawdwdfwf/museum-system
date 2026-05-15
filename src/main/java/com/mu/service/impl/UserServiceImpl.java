package com.mu.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.crypto.digest.DigestUtil;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import com.mu.mapper.UserMapper;
import com.mu.pojo.dto.LoginReq;
import com.mu.pojo.dto.RegisterReq;
import com.mu.pojo.entity.User;
import com.mu.service.UserService;
import org.springframework.stereotype.Service;

import static com.mu.pojo.entity.table.UserTableDef.USER;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Override
    public void register(RegisterReq req) {
        User exist = getOne(QueryWrapper.create()
                .where(USER.USERNAME.eq(req.getUsername())));
        if (exist != null) {
            throw new RuntimeException("用户名已存在");
        }
        User user = new User()
                .setUsername(req.getUsername())
                .setPassword(DigestUtil.md5Hex(req.getPassword()))
                .setNickname(req.getNickname() != null ? req.getNickname() : req.getUsername())
                .setStatus(User.ENABLE);
        save(user);
    }

    @Override
    public String login(LoginReq req) {
        User user = getOne(QueryWrapper.create()
                .where(USER.USERNAME.eq(req.getUsername())));
        if (user == null || !user.getPassword().equals(DigestUtil.md5Hex(req.getPassword()))) {
            throw new RuntimeException("用户名或密码错误");
        }
        if (user.getStatus() == null || user.getStatus().equals(User.DISABLE)) {
            throw new RuntimeException("账号已被禁用");
        }
        StpUtil.login(user.getId());
        return StpUtil.getTokenValue();
    }
}
