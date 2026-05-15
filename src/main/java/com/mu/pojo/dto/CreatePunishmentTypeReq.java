package com.mu.pojo.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreatePunishmentTypeReq {

    @NotBlank(message = "处罚类型编码不能为空")
    private String typeCode;

    @NotBlank(message = "处罚名称不能为空")
    private String typeName;

    private String description;
}
