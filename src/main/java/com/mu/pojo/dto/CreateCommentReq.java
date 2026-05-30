package com.mu.pojo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class CreateCommentReq {

    /** 文物ID */
    @NotNull(message = "文物ID不能为空")
    private Long relicId;

    /** 评论内容 */
    @NotBlank(message = "评论内容不能为空")
    private String content;

    /** 图片URL列表 */
    private List<String> imageUrls;
}
