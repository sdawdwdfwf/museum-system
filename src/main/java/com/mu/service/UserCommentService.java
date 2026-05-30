package com.mu.service;

import com.mybatisflex.core.service.IService;
import com.mu.pojo.dto.CreateCommentReq;
import com.mu.pojo.entity.UserComment;

public interface UserCommentService extends IService<UserComment> {

    void create(CreateCommentReq req);
}
