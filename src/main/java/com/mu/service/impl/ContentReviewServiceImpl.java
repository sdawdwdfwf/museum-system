package com.mu.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryMethods;
import com.mybatisflex.core.query.QueryWrapper;
import static com.mybatisflex.core.query.QueryMethods.case_;
import static com.mybatisflex.core.query.QueryMethods.sum;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import com.mu.mapper.ContentReviewMapper;
import com.mu.pojo.dto.ContentReviewQueryReq;
import com.mu.pojo.dto.PageResult;
import com.mu.pojo.dto.ReviewStatsQueryReq;
import com.mu.pojo.dto.SubmitReviewReq;
import com.mu.pojo.entity.ContentReview;
import com.mu.pojo.entity.SensitiveWord;
import com.mu.pojo.vo.ReviewStatsVo;
import com.mu.service.ContentReviewService;
import com.mu.service.SensitiveWordService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static com.mu.pojo.entity.table.ContentReviewTableDef.CONTENT_REVIEW;

@Service
@RequiredArgsConstructor
public class ContentReviewServiceImpl extends ServiceImpl<ContentReviewMapper, ContentReview> implements ContentReviewService {

    private final SensitiveWordService sensitiveWordService;

    @Override
    public boolean submit(SubmitReviewReq req) {
        boolean passed = autoCheck(req.getContentText());
        ContentReview review = new ContentReview()
                .setUserId(req.getUserId())
                .setContentType(req.getContentType())
                .setContentText(req.getContentText())
                .setMediaUrl(req.getMediaUrl())
                .setSourceSystem(req.getSourceSystem())
                .setStatus(passed ? ContentReview.APPROVED : ContentReview.PENDING)
                .setReviewTime(passed ? LocalDateTime.now() : null);
        this.save(review);
        return passed;
    }

    private boolean autoCheck(String contentText) {
        if (contentText == null || contentText.isBlank()) {
            return true;
        }
        List<String> words = sensitiveWordService.list().stream()
                .map(SensitiveWord::getWord)
                .toList();
        for (String word : words) {
            if (contentText.contains(word)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public PageResult<ContentReview> page(ContentReviewQueryReq req) {
        QueryWrapper qw = QueryWrapper.create()
                .eq(ContentReview::getContentType, req.getContentType(),
                        req.getContentType() != null && StrUtil.isNotBlank(req.getContentType()))
                .eq(ContentReview::getSourceSystem, req.getSourceSystem(),
                        req.getSourceSystem() != null && StrUtil.isNotBlank(req.getSourceSystem()))
                .eq(ContentReview::getStatus, req.getStatus(), req.getStatus() != null)
                .ge(ContentReview::getCreateTime, req.getStartTime(), req.getStartTime() != null)
                .le(ContentReview::getCreateTime, req.getEndTime(), req.getEndTime() != null)
                .orderBy(ContentReview::getCreateTime, false);
        Page<ContentReview> page = new Page<>(req.getPageNum(), req.getPageSize());
        Page<ContentReview> result = this.page(page, qw);
        return new PageResult<>(result.getRecords(), result.getTotalRow(),
                req.getPageNum(), req.getPageSize());
    }

    @Override
    @Transactional
    public void approveBatch(List<Long> ids) {
        long reviewerId = StpUtil.getLoginIdAsLong();
        LocalDateTime now = LocalDateTime.now();
        List<ContentReview> list = ids.stream()
                .map(id -> new ContentReview()
                        .setId(id)
                        .setStatus(ContentReview.APPROVED)
                        .setReviewerId(reviewerId)
                        .setReviewTime(now))
                .toList();
        this.updateBatch(list);
    }

    @Override
    @Transactional
    public void rejectBatch(List<Long> ids, String reason) {
        long reviewerId = StpUtil.getLoginIdAsLong();
        LocalDateTime now = LocalDateTime.now();
        List<ContentReview> list = ids.stream()
                .map(id -> new ContentReview()
                        .setId(id)
                        .setStatus(ContentReview.REJECTED)
                        .setRejectReason(reason)
                        .setReviewerId(reviewerId)
                        .setReviewTime(now))
                .toList();
        this.updateBatch(list);
    }

    @Override
    public ReviewStatsVo stats(ReviewStatsQueryReq req) {
        LocalDateTime startTime = req.getStartDate() != null
                ? req.getStartDate().atStartOfDay() : LocalDateTime.now().minusDays(30).toLocalDate().atStartOfDay();
        LocalDateTime endTime = req.getEndDate() != null
                ? req.getEndDate().plusDays(1).atStartOfDay() : LocalDateTime.now().plusDays(1).toLocalDate().atStartOfDay();
        QueryWrapper qw = QueryWrapper.create()
                .select(QueryMethods.count().as("total_count"),
                        sum(case_().when(CONTENT_REVIEW.STATUS.eq(ContentReview.APPROVED)).then(1).else_(0).end()).as("approved_count"),
                        sum(case_().when(CONTENT_REVIEW.STATUS.eq(ContentReview.REJECTED)).then(1).else_(0).end()).as("rejected_count"))
                .where(CONTENT_REVIEW.STATUS.in(ContentReview.APPROVED, ContentReview.REJECTED))
                .and(CONTENT_REVIEW.CREATE_TIME.between(startTime, endTime))
                .and(CONTENT_REVIEW.REVIEWER_ID.eq(req.getReviewerId(), req.getReviewerId() != null));
        ReviewStatsVo vo = mapper.selectOneByQueryAs(qw, ReviewStatsVo.class);
        if (vo != null && vo.getTotalCount() > 0) {
            vo.setApprovalRate(String.format("%.1f%%", vo.getApprovedCount() * 100.0 / vo.getTotalCount()));
            vo.setRejectionRate(String.format("%.1f%%", vo.getRejectedCount() * 100.0 / vo.getTotalCount()));
        }
        return vo;
    }
}
