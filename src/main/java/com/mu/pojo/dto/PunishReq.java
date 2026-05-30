package com.mu.pojo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PunishReq {

    /** 被处罚的用户ID */
    @NotNull(message = "用户ID不能为空")
    private Long userId;

    /** 处罚类型ID */
    @NotNull(message = "处罚类型ID不能为空")
    private Integer punishmentTypeId;

    /** 处罚原因 */
    @NotBlank(message = "处罚原因不能为空")
    private String reason;

    /** 处罚持续时间（秒），-1 表示永久 */
    @NotNull(message = "处罚持续时间不能为空")
    private Long duration;
}
