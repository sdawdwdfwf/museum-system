package com.mu.pojo.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class BatchSensitiveWordReq {

    @NotEmpty(message = "敏感词列表不能为空")
    private List<String> words;

    private String category;
}
