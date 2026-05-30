package com.mu.pojo.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreatePunishmentTypeReq {

    /** 处罚类型编码（如 ban_comment、ban_upload） */
    @NotBlank(message = "处罚类型编码不能为空")
    private String typeCode;

    /** 处罚名称（如 禁止评论） */
    @NotBlank(message = "处罚名称不能为空")
    private String typeName;

    /** 处罚说明 */
    private String description;
}
