package com.mu.pojo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateAdminReq {

    @NotBlank(message = "用户名不能为空")
    private String username;

    @NotNull(message = "角色ID不能为空")
    private Long roleId;
}
