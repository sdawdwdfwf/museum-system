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

    /** 超级管理员 */
    public static final long SUPER_ADMIN = 1;
    /** 数据管理员 */
    public static final long DATA_ADMIN = 2;
    /** 内容管理员 */
    public static final long CONTENT_ADMIN = 3;
    /** 普通用户 */
    public static final long USER = 4;

    /** 状态：1启用 0禁用 */
    public static final int ENABLE = 1;
    public static final int DISABLE = 0;
    private Integer status;

    @RelationManyToMany(selfField = "id", targetField = "id",
            joinTable = "sys_role_permission",
            joinSelfColumn = "role_id", joinTargetColumn = "permission_id")
    private List<Permission> permissions;
}
