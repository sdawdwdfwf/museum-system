package com.mu.pojo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class KgRelationReq {

    @NotNull(message = "主体ID不能为空")
    private Long subjectId;

    @NotBlank(message = "主体类型不能为空")
    private String subjectType;

    @NotNull(message = "客体ID不能为空")
    private Long objectId;

    @NotBlank(message = "客体类型不能为空")
    private String objectType;

    @NotBlank(message = "关系名称不能为空")
    private String relationName;
}