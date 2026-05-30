package com.mu.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import com.mu.mapper.UserCommentImageMapper;
import com.mu.mapper.UserCommentMapper;
import com.mu.mapper.UserLikeMapper;
import com.mu.pojo.dto.CommentQueryReq;
import com.mu.pojo.dto.CreateCommentReq;
import com.mu.pojo.dto.PageResult;
import com.mu.pojo.dto.SubmitReviewReq;
import com.mu.pojo.entity.UserComment;
import com.mu.pojo.entity.UserCommentImage;
import com.mu.pojo.entity.UserLike;
import com.mu.pojo.vo.CommentVo;
import com.mu.pojo.enums.PunishmentTypeEnum;
import com.mu.service.ContentReviewService;
import com.mu.service.PunishmentService;
import com.mu.service.UserCommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserCommentServiceImpl extends ServiceImpl<UserCommentMapper, UserComment> implements UserCommentService {

    private final UserCommentImageMapper imageMapper;
    private final UserLikeMapper userLikeMapper;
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

    @Override
    public PageResult<CommentVo> page(CommentQueryReq req) {
        QueryWrapper qw = QueryWrapper.create()
                .eq(UserComment::getRelicId, req.getRelicId())
                .eq(UserComment::getStatus, UserComment.NORMAL)
                .orderBy(UserComment::getLikeCount, false);
        Page<UserComment> page = new Page<>(req.getPageNum(), req.getPageSize());
        Page<UserComment> result = this.page(page, qw);
        List<UserComment> comments = result.getRecords();
        if (comments == null || comments.isEmpty()) {
            return new PageResult<>(List.of(), result.getTotalRow(),
                    req.getPageNum(), req.getPageSize());
        }
        List<Long> commentIds = comments.stream().map(UserComment::getId).toList();
        List<UserComment> withRelations = mapper.selectListWithRelationsByQuery(
                QueryWrapper.create().where(UserComment::getId).in(commentIds)
                        .orderBy(UserComment::getLikeCount, false));
        if(withRelations == null || withRelations.isEmpty()) {
            return new PageResult<>(List.of(), result.getTotalRow(),
                    req.getPageNum(), req.getPageSize());
        }
        Set<Long> likedIds;
        try {
            long userId = StpUtil.getLoginIdAsLong();
            likedIds = Objects.requireNonNull(userLikeMapper.selectListByQuery(QueryWrapper.create()
                            .where("user_id = ?", userId)
                            .and("target_type = ?", UserLike.Comment)
                            .and("target_id IN (?)", commentIds)))
                    .stream().map(UserLike::getTargetId).collect(Collectors.toSet());
        } catch (Exception e) {
            likedIds = Collections.emptySet();
        }
        final Set<Long> finalLikedIds = likedIds;
        List<CommentVo> vos = withRelations.stream().map(c -> {
            CommentVo vo = new CommentVo();
            vo.setId(c.getId());
            vo.setUserId(c.getUserId());
            vo.setContent(c.getContent());
            vo.setLikeCount(c.getLikeCount());
            vo.setCreateTime(c.getCreateTime());
            if (c.getUser() != null) {
                vo.setUsername(c.getUser().getUsername());
                vo.setAvatarUrl(c.getUser().getAvatarUrl());
            } else {
                vo.setUsername("该用户已注销");
            }
            if (c.getImages() != null) {
                vo.setImages(c.getImages().stream()
                        .sorted(Comparator.comparing(UserCommentImage::getSortOrder))
                        .map(UserCommentImage::getImageUrl).toList());
            }
            vo.setLiked(finalLikedIds.contains(c.getId()));
            return vo;
        }).toList();
        return new PageResult<>(vos, result.getTotalRow(),
                req.getPageNum(), req.getPageSize());
    }

    @Override
    @Transactional
    public void like(Long commentId) {
        long userId = StpUtil.getLoginIdAsLong();
        UserLike like = userLikeMapper.selectOneByQuery(QueryWrapper.create()
                .where("user_id = ?", userId)
                .and("target_type = ?", UserLike.Comment)
                .and("target_id = ?", commentId));
        if (like != null) {
            userLikeMapper.delete(like);
        } else {
            userLikeMapper.insert(new UserLike()
                    .setUserId(userId)
                    .setTargetType(UserLike.Comment)
                    .setTargetId(commentId)
                    .setCreateTime(LocalDateTime.now()));
        }
    }
}
