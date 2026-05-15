package com.mu.pojo.entity;

import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.RelationManyToOne;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

@Data
@Accessors(chain = true)
@Table("sys_user")
public class User {

    /** 用户ID */
    @Id(keyType = KeyType.Auto)
    private Long id;

    /** 用户名 */
    private String username;

    /** 密码 */
    private String password;

    /** 昵称 */
    private String nickname;

    /** 头像url */
    private String avatarUrl;

    /** 注册来源(如: web harmony) */
    private String registerSource;

    /** 状态：1启用 0禁用 */
    public static final int ENABLE = 1;
    public static final int DISABLE = 0;
    private Integer status;

    /** 关联的角色ID */
    private Long roleId;

    /** 创建时间 */
    @Column(onInsertValue = "now()")
    private LocalDateTime createTime;

    /** 更新时间 */
    @Column(onInsertValue = "now()", onUpdateValue = "now()")
    private LocalDateTime updateTime;

    @RelationManyToOne(selfField = "roleId", targetField = "id")
    private Role role;
}
