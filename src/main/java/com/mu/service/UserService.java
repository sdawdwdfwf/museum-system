package com.mu.service;

import com.mybatisflex.core.service.IService;
import com.mu.pojo.dto.CreateAdminReq;
import com.mu.pojo.dto.LoginReq;
import com.mu.pojo.dto.RegisterReq;
import com.mu.pojo.dto.UpdateProfileReq;
import com.mu.pojo.entity.User;

public interface UserService extends IService<User> {

    void register(RegisterReq req, String source);

    String login(LoginReq req);

    void updateProfile(UpdateProfileReq req);

    void createAdmin(CreateAdminReq req);
}
