package com.mu.pojo.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.RelationManyToMany;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

@Data
@Accessors(chain = true)
@Table("sys_role")
public class Role {

    /** 角色ID */
    @Id(keyType = KeyType.Auto)
    private Long id;

    /** 角色编码(如: admin) */
    private String roleCode;

    /** 角色名称(如: 管理员) */
    private String roleName;

    /** 角色描述 */
    private String description;

    /** 状态：1启用 0禁用 */
    public static final int ENABLE = 1;
    public static final int DISABLE = 0;
    private Integer status;

    @RelationManyToMany(selfField = "id", targetField = "id",
            joinTable = "sys_role_permission",
            joinSelfColumn = "role_id", joinTargetColumn = "permission_id")
    private List<Permission> permissions;
}
