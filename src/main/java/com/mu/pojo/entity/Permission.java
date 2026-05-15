package com.mu.pojo.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
@Table("sys_permission")
public class Permission {

    /** 权限ID */
    @Id(keyType = KeyType.Auto)
    private Long id;

    /** 权限标识(如: user:add) */
    private String permCode;

    /** 权限名称 */
    private String permName;
}
