package com.mu.pojo.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class BatchSensitiveWordReq {

    /** 敏感词列表 */
    @NotEmpty(message = "敏感词列表不能为空")
    private List<String> words;

    /** 分类（如 政治、暴恐、违禁） */
    private String category;
}
