package com.mu.pojo.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class CommentQueryReq extends PageQuery {

    /** 文物ID */
    @NotNull(message = "文物ID不能为空")
    private Long relicId;
}
