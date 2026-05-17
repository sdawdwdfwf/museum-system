package com.mu.pojo.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class KgEntityReq {

    @NotBlank(message = "实体名称不能为空")
    private String entityName;

    private String entityType;

    private String description;
}