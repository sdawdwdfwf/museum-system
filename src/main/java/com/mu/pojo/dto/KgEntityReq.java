package com.mu.pojo.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class KgEntityReq {

    /** 实体名称 */
    @NotBlank(message = "实体名称不能为空")
    private String entityName;

    /** 实体类型 */
    private String entityType;

    /** 实体描述 */
    private String description;
}
