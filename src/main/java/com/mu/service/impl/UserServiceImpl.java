package com.mu.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.crypto.digest.DigestUtil;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import com.mu.mapper.UserMapper;
import com.mu.pojo.dto.CreateAdminReq;
import com.mu.pojo.dto.LoginReq;
import com.mu.pojo.dto.PageResult;
import com.mu.pojo.dto.RegisterReq;
import com.mu.pojo.dto.UpdateProfileReq;
import com.mu.pojo.dto.UserQueryReq;
import com.mu.pojo.entity.Role;
import com.mu.pojo.entity.User;
import com.mu.pojo.vo.UserInfoVo;
import com.mu.service.UserService;
import org.springframework.stereotype.Service;

import static com.mu.pojo.entity.table.UserTableDef.USER;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Override
    public void register(RegisterReq req, String source) {
        if (!req.getPassword().equals(req.getConfirmPassword())) {
            throw new RuntimeException("两次输入的密码不一致");
        }
        User exist = this.getOne(QueryWrapper.create()
                .where(USER.USERNAME.eq(req.getUsername())));
        if (exist != null) {
            throw new RuntimeException("用户名已存在");
        }
        User user = new User()
                .setUsername(req.getUsername())
                .setPassword(DigestUtil.md5Hex(req.getPassword()))
                .setNickname(req.getUsername())
                .setRoleId(Role.USER)
                .setRegisterSource(source)
                .setStatus(User.ENABLE);
        this.save(user);
    }

    @Override
    public String login(LoginReq req) {
        User user = this.getOne(QueryWrapper.create()
                .where(USER.USERNAME.eq(req.getUsername())));
        if (user == null || !user.getPassword().equals(DigestUtil.md5Hex(req.getPassword()))) {
            throw new RuntimeException("用户名或密码错误");
        }
        if (user.getStatus() == null || user.getStatus().equals(User.DISABLE)) {
            throw new RuntimeException("账号已被禁用");
        }
        StpUtil.checkDisable(user.getId(), "account");
        StpUtil.login(user.getId());
        StpUtil.getTokenSession().set("user", user);
        return StpUtil.getTokenValue();
    }

    @Override
    public void updateProfile(UpdateProfileReq req) {
        long userId = StpUtil.getLoginIdAsLong();
        User user = new User()
                .setId(userId)
                .setNickname(req.getNickname())
                .setPassword(DigestUtil.md5Hex(req.getPassword()))
                .setAvatarUrl(req.getAvatarUrl());
        this.updateById(user);
    }

    @Override
    public void createAdmin(CreateAdminReq req) {
        User exist = this.getOne(QueryWrapper.create()
                .where(USER.USERNAME.eq(req.getUsername())));
        if (exist != null) {
            throw new RuntimeException("用户名已存在");
        }
        User user = new User()
                .setUsername(req.getUsername())
                .setPassword(DigestUtil.md5Hex("123456"))
                .setNickname(req.getUsername())
                .setRoleId(req.getRoleId())
                .setRegisterSource("system")
                .setStatus(User.ENABLE);
        this.save(user);
    }

    @Override
    public PageResult<UserInfoVo> page(UserQueryReq req) {
        boolean hasUsername = req.getUsername() != null && !req.getUsername().isBlank();
        boolean hasSource = req.getRegisterSource() != null && !req.getRegisterSource().isBlank();
        QueryWrapper qw = QueryWrapper.create()
                .like(User::getUsername, req.getUsername(), hasUsername)
                .eq(User::getRegisterSource, req.getRegisterSource(), hasSource)
                .eq(User::getRoleId, req.getRoleId(), req.getRoleId() != null)
                .eq(User::getStatus, req.getStatus(), req.getStatus() != null)
                .ge(User::getCreateTime, req.getStartTime(), req.getStartTime() != null)
                .le(User::getCreateTime, req.getEndTime(), req.getEndTime() != null);
        Page<UserInfoVo> page = new Page<>(req.getPageNum(), req.getPageSize());
        Page<UserInfoVo> result = mapper.paginateAs(page, qw, UserInfoVo.class);
        return new PageResult<>(result.getRecords(), result.getTotalRow(),
                req.getPageNum(), req.getPageSize());
    }
}
