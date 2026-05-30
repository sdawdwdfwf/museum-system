package com.mu.pojo.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class UpdateRolePermReq {

    /** 角色ID */
    @NotNull(message = "角色ID不能为空")
    private Long roleId;

    /** 权限ID列表 */
    @NotNull(message = "权限ID列表不能为空")
    private List<Long> permIds;
}
