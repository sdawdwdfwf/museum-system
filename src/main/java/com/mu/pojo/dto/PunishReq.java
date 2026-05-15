package com.mu.pojo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PunishReq {

    @NotNull(message = "用户ID不能为空")
    private Long userId;

    @NotNull(message = "处罚类型ID不能为空")
    private Integer punishmentTypeId;

    @NotBlank(message = "处罚原因不能为空")
    private String reason;

    @NotNull(message = "处罚持续时间不能为空")
    private Long duration;
}
