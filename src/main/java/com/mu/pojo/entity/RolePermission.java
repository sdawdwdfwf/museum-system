package com.mu.pojo.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
@Table("sys_role_permission")
public class RolePermission {

    @Id
    private Long roleId;

    @Id
    private Long permissionId;
}
