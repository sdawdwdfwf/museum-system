package com.mu.pojo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class KgRelationReq {

    /** 主体ID */
    @NotNull(message = "主体ID不能为空")
    private Long subjectId;

    /** 主体类型（relic 文物，entity 实体） */
    @NotBlank(message = "主体类型不能为空")
    private String subjectType;

    /** 客体ID */
    @NotNull(message = "客体ID不能为空")
    private Long objectId;

    /** 客体类型（relic 文物，entity 实体） */
    @NotBlank(message = "客体类型不能为空")
    private String objectType;

    /** 关系名称 */
    @NotBlank(message = "关系名称不能为空")
    private String relationName;
}
