package com.mu.pojo.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class SubmitReviewReq {

    /** 内容类型：comment评论 image图片 video视频 */
    @NotBlank(message = "内容类型不能为空")
    private String contentType;

    /** 文本内容（评论等） */
    private String contentText;

    /** 媒体文件URL */
    private String mediaUrl;

    /** 来源子系统（app/web） */
    private String sourceSystem;

    /** 来源用户ID（内容发布者） */
    private Long userId;
}
