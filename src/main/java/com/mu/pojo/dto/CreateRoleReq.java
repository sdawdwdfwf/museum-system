package com.mu.pojo.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateRoleReq {

    /** 角色编码（如 admin） */
    @NotBlank(message = "角色编码不能为空")
    private String roleCode;

    /** 角色名称（如 管理员） */
    @NotBlank(message = "角色名称不能为空")
    private String roleName;

    /** 角色描述 */
    private String description;
}
