package com.mu.pojo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class CreateCommentReq {

    @NotNull(message = "文物ID不能为空")
    private Long relicId;

    @NotBlank(message = "评论内容不能为空")
    private String content;

    private List<String> imageUrls;
}
