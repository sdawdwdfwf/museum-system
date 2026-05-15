package com.mu.service;

import com.mybatisflex.core.service.IService;
import com.mu.pojo.dto.ContentReviewQueryReq;
import com.mu.pojo.dto.PageResult;
import com.mu.pojo.dto.SubmitReviewReq;
import com.mu.pojo.entity.ContentReview;

import java.util.List;

public interface ContentReviewService extends IService<ContentReview> {

    PageResult<ContentReview> page(ContentReviewQueryReq req);

    void approveBatch(List<Long> ids);

    void rejectBatch(List<Long> ids, String reason);

    void submit(SubmitReviewReq req);
}
