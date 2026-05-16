package com.mu.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.mu.pojo.entity.SensitiveWord;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import com.mu.mapper.ContentReviewMapper;
import com.mu.pojo.dto.ContentReviewQueryReq;
import com.mu.pojo.dto.PageResult;
import com.mu.pojo.dto.SubmitReviewReq;
import com.mu.pojo.entity.ContentReview;
import com.mu.service.ContentReviewService;
import com.mu.service.SensitiveWordService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class ContentReviewServiceImpl extends ServiceImpl<ContentReviewMapper, ContentReview> implements ContentReviewService {

    private static final String REVIEW_QUEUE = "review:queue";

    private final StringRedisTemplate redisTemplate;
    private final SensitiveWordService sensitiveWordService;

    @Override
    public void submit(SubmitReviewReq req) {
        ContentReview review = new ContentReview()
                .setUserId(req.getUserId())
                .setContentType(req.getContentType())
                .setContentText(req.getContentText())
                .setMediaUrl(req.getMediaUrl())
                .setSourceSystem(req.getSourceSystem())
                .setStatus(ContentReview.PENDING);
        this.save(review);
        redisTemplate.opsForZSet().add(REVIEW_QUEUE, review.getId().toString(),
                System.currentTimeMillis());
    }

//    @Scheduled(fixedDelay = 0)
//    public void autoReview() throws InterruptedException {
//        Set<String> ids = redisTemplate.opsForZSet().rangeByScore(REVIEW_QUEUE, 0,
//                System.currentTimeMillis(), 0, 1);
//        if (ids == null || ids.isEmpty()) {
//            Thread.sleep(500);
//            return;
//        }
//        Long id = Long.valueOf(ids.iterator().next());
//        redisTemplate.opsForZSet().remove(REVIEW_QUEUE, id.toString());
//        ContentReview review = this.getById(id);
//        if (review == null) {
//            return;
//        }
//        boolean passed = autoCheck(review);
//        if (passed) {
//            review.setStatus(ContentReview.APPROVED)
//                    .setReviewTime(LocalDateTime.now());
//            this.updateById(review);
//        }
//    }

    private boolean autoCheck(ContentReview review) {
        if (review.getContentText() == null || review.getContentText().isBlank()) {
            return true;
        }
        List<String> words = sensitiveWordService.list().stream()
                .map(SensitiveWord::getWord)
                .toList();
        for (String word : words) {
            if (review.getContentText().contains(word)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public PageResult<ContentReview> page(ContentReviewQueryReq req) {
        QueryWrapper qw = QueryWrapper.create()
                .eq(ContentReview::getContentType, req.getContentType(),
                        req.getContentType() != null && !req.getContentType().isBlank())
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
}
