package com.mu.pojo.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class ReviewBatchReq {

    /** 审核ID列表 */
    @NotEmpty(message = "审核ID列表不能为空")
    private List<Long> ids;

    /** 拒绝原因（拒绝时必填） */
    private String reason;
}
