package com.mu.pojo.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class CommentVo {

    private Long id;
    private Long userId;
    private String content;
    private Integer likeCount;
    private LocalDateTime createTime;
    private List<String> images;
    private String username;
    private String avatarUrl;
    private Boolean liked;
}
