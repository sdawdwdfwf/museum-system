package com.mu.service;

import com.mybatisflex.core.service.IService;
import com.mu.pojo.dto.CommentQueryReq;
import com.mu.pojo.dto.CreateCommentReq;
import com.mu.pojo.dto.PageResult;
import com.mu.pojo.entity.UserComment;
import com.mu.pojo.vo.CommentVo;

public interface UserCommentService extends IService<UserComment> {

    void create(CreateCommentReq req);

    PageResult<CommentVo> page(CommentQueryReq req);

    void like(Long commentId);
}
