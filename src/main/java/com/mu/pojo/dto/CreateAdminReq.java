package com.mu.pojo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateAdminReq {

    /** 用户名 */
    @NotBlank(message = "用户名不能为空")
    private String username;

    /** 角色ID */
    @NotNull(message = "角色ID不能为空")
    private Long roleId;
}
