package com.mu.pojo.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class ReviewBatchReq {

    @NotEmpty(message = "审核ID列表不能为空")
    private List<Long> ids;

    private String reason;
}
