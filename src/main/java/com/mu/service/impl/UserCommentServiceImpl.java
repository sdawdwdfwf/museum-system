package com.mu.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import com.mu.mapper.UserCommentImageMapper;
import com.mu.mapper.UserCommentMapper;
import com.mu.pojo.dto.CreateCommentReq;
import com.mu.pojo.dto.SubmitReviewReq;
import com.mu.pojo.entity.UserComment;
import com.mu.pojo.entity.UserCommentImage;
import com.mu.pojo.enums.PunishmentTypeEnum;
import com.mu.service.ContentReviewService;
import com.mu.service.PunishmentService;
import com.mu.service.UserCommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserCommentServiceImpl extends ServiceImpl<UserCommentMapper, UserComment> implements UserCommentService {

    private final UserCommentImageMapper imageMapper;
    private final PunishmentService punishmentService;
    private final ContentReviewService contentReviewService;

    @Override
    @Transactional
    public void create(CreateCommentReq req) {
        long userId = StpUtil.getLoginIdAsLong();
        if (punishmentService.isPunished(userId, PunishmentTypeEnum.COMMENT.getCode())) {
            throw new RuntimeException("您已被禁止评论");
        }
        boolean passed = contentReviewService.submit(new SubmitReviewReq()
                .setUserId(userId)
                .setContentType("comment")
                .setContentText(req.getContent())
                .setSourceSystem("app"));
        UserComment comment = new UserComment()
                .setUserId(userId)
                .setRelicId(req.getRelicId())
                .setContent(req.getContent())
                .setLikeCount(0)
                .setStatus(passed ? UserComment.NORMAL : UserComment.HIDDEN);
        this.save(comment);
        if (req.getImageUrls() != null && !req.getImageUrls().isEmpty()) {
            List<UserCommentImage> images = new ArrayList<>();
            for (int i = 0; i < req.getImageUrls().size(); i++) {
                images.add(new UserCommentImage()
                        .setCommentId(comment.getId())
                        .setImageUrl(req.getImageUrls().get(i))
                        .setSortOrder(i));
            }
            imageMapper.insertBatch(images);
        }
    }
}
