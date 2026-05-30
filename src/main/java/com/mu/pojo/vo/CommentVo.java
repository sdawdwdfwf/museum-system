package com.mu.pojo.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class CommentVo {

    /** 评论ID */
    private Long id;

    /** 评论用户ID */
    private Long userId;

    /** 评论内容 */
    private String content;

    /** 获赞数 */
    private Integer likeCount;

    /** 评论时间 */
    private LocalDateTime createTime;

    /** 图片URL列表 */
    private List<String> images;

    /** 评论用户名称 */
    private String username;

    /** 评论用户头像 */
    private String avatarUrl;

    /** 当前用户是否已点赞 */
    private Boolean liked;
}
