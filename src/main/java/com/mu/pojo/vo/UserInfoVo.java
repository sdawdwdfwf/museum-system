package com.mu.pojo.vo;

import lombok.Data;

import java.util.List;

@Data
public class UserInfoVo {

    /** 用户ID */
    private Long id;
    /** 用户名 */
    private String username;
    /** 昵称 */
    private String nickname;
    /** 头像URL */
    private String avatarUrl;
    /** 注册来源 */
    private String registerSource;
    /** 状态：1启用 0禁用 */
    private Integer status;
    /** 角色ID */
    private Long roleId;
    /** 权限码列表（仅system来源用户返回） */
    private List<String> permissions;
}
